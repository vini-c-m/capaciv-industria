package capaciv.videos;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import com.mendix.core.Core;
import com.mendix.logging.ILogNode;
import com.mendix.systemwideinterfaces.core.IContext;
import com.mendix.systemwideinterfaces.core.IMendixObject;

/**
 * Consulta ao serviço de videoaulas.
 *
 * Os dados do YouTube ficam só na memória deste processo: nunca vão para o banco
 * nem para as cópias de segurança. O token é cifrado com AES-256-GCM; a chave de
 * cifra é gerada no ambiente e guardada no armazenamento de arquivos.
 */
public final class ServicoVideos {
	public static final String ERRO = "erro:";

	private static final ILogNode LOG = Core.getLogger("Videoaulas");
	private static final Pattern ENDERECO = Pattern.compile("https://capaciv-videos\\.[a-z0-9-]{1,63}\\.workers\\.dev");
	private static final Pattern CODIGO = Pattern.compile("\"erro\"\\s*:\\s*\"([a-z_]{1,40})\"");
	private static final Set<String> CODIGOS = Set.of("nao_autorizado", "nao_configurado", "muitas_requisicoes",
			"cota_esgotada", "chave_recusada", "youtube_indisponivel");

	private static final long VALIDADE = TimeUnit.HOURS.toMillis(24);
	private static final long LIMITE = TimeUnit.DAYS.toMillis(7);
	private static final long ESPERA = TimeUnit.MINUTES.toMillis(15);
	private static final int TAMANHO_MAXIMO = 256 * 1024;

	private static final SecureRandom ALEATORIO = new SecureRandom();
	private static final HttpClient CLIENTE = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3))
			.followRedirects(HttpClient.Redirect.NEVER).build();
	private static final ReentrantLock TRAVA = new ReentrantLock();
	private static final Set<String> ACEITES = Collections.newSetFromMap(new LinkedHashMap<String, Boolean>() {
		private static final long serialVersionUID = 1L;

		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Boolean> antigo) {
			return size() > 2000;
		}
	});

	private static String corpo;
	private static long corpoEm;
	private static long falhaEm;
	private static String falha = "";

	private ServicoVideos() {
	}

	public static boolean enderecoValido(String endereco) {
		return endereco != null && ENDERECO.matcher(endereco).matches();
	}

	/** Devolve o JSON do serviço ou "erro:codigo". Uma consulta por vez para todo o app. */
	public static String buscar(IContext contexto, IMendixObject chave, String cifrado, String endereco) throws InterruptedException {
		if (chave == null || cifrado == null || cifrado.isEmpty() || !enderecoValido(endereco)) {
			return ERRO + "nao_configurado";
		}
		if (!TRAVA.tryLock(8, TimeUnit.SECONDS)) {
			return ERRO + "servico_indisponivel";
		}
		try {
			long agora = System.currentTimeMillis();
			if (corpo != null && agora - corpoEm < VALIDADE) {
				return corpo;
			}
			if (agora - falhaEm >= ESPERA) {
				String codigo = consultar(contexto, chave, cifrado, endereco);
				if (codigo.isEmpty()) {
					return corpo;
				}
				falha = codigo;
				falhaEm = System.currentTimeMillis();
				LOG.warn("Videoaulas indisponíveis (" + codigo + "). Nova tentativa automática em 15 min.");
			}
			if (corpo != null && agora - corpoEm < LIMITE) {
				return corpo;
			}
			corpo = null;
			return ERRO + falha;
		} finally {
			TRAVA.unlock();
		}
	}

	private static String consultar(IContext contexto, IMendixObject chave, String cifrado, String endereco) {
		String token;
		try {
			token = decifrar(lerChave(contexto, chave), cifrado, endereco);
		} catch (Exception e) {
			return "token_ilegivel";
		}
		try {
			HttpRequest pedido = HttpRequest.newBuilder(URI.create(endereco + "/v1/videos")).timeout(Duration.ofSeconds(6))
					.header("Authorization", "Bearer " + token).header("Accept", "application/json").GET().build();
			HttpResponse<InputStream> resposta = CLIENTE.send(pedido, HttpResponse.BodyHandlers.ofInputStream());
			byte[] dados;
			try (InputStream entrada = resposta.body()) {
				dados = entrada.readNBytes(TAMANHO_MAXIMO + 1);
			}
			String texto = new String(dados, StandardCharsets.UTF_8).trim();
			if (resposta.statusCode() != 200) {
				Matcher m = CODIGO.matcher(texto);
				return m.find() && CODIGOS.contains(m.group(1)) ? m.group(1) : "servico_indisponivel";
			}
			if (dados.length > TAMANHO_MAXIMO || !texto.startsWith("{") || !texto.endsWith("}")) {
				return "resposta_invalida";
			}
			corpo = texto;
			corpoEm = System.currentTimeMillis();
			return "";
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return "servico_indisponivel";
		} catch (Exception e) {
			return "servico_indisponivel";
		}
	}

	/** Descarta uma resposta que não passou na validação do app. */
	public static void recusar() {
		TRAVA.lock();
		try {
			corpo = null;
			falha = "resposta_invalida";
			falhaEm = System.currentTimeMillis();
		} finally {
			TRAVA.unlock();
		}
	}

	/** Cifra o token. O endereço entra na autenticação: trocá-lo no banco invalida o token. */
	public static String cifrar(IContext contexto, IMendixObject chave, String token, String endereco) throws Exception {
		if (!enderecoValido(endereco) || token == null || !token.trim().matches("[0-9a-f]{64}")) {
			throw new IllegalArgumentException("Endereço ou token fora do formato esperado.");
		}
		byte[] segredo = lerChave(contexto, chave);
		if (segredo == null) {
			segredo = new byte[32];
			ALEATORIO.nextBytes(segredo);
			Core.storeFileDocumentContent(contexto, chave, "videoaulas.bin", new ByteArrayInputStream(segredo));
		}
		byte[] iv = new byte[12];
		ALEATORIO.nextBytes(iv);
		byte[] fechado = cifra(Cipher.ENCRYPT_MODE, segredo, iv, endereco).doFinal(token.trim().getBytes(StandardCharsets.UTF_8));
		byte[] tudo = Arrays.copyOf(iv, iv.length + fechado.length);
		System.arraycopy(fechado, 0, tudo, iv.length, fechado.length);
		TRAVA.lock();
		try {
			corpo = null;
			falhaEm = 0;
			falha = "";
		} finally {
			TRAVA.unlock();
		}
		return Base64.getEncoder().encodeToString(tudo);
	}

	private static String decifrar(byte[] segredo, String cifrado, String endereco) throws GeneralSecurityException {
		byte[] tudo = Base64.getDecoder().decode(cifrado);
		byte[] iv = Arrays.copyOf(tudo, 12);
		return new String(cifra(Cipher.DECRYPT_MODE, segredo, iv, endereco).doFinal(tudo, 12, tudo.length - 12), StandardCharsets.UTF_8);
	}

	private static Cipher cifra(int modo, byte[] segredo, byte[] iv, String endereco) throws GeneralSecurityException {
		Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
		c.init(modo, new SecretKeySpec(segredo, "AES"), new GCMParameterSpec(128, iv));
		c.updateAAD(("capaciv-videos|" + endereco).getBytes(StandardCharsets.UTF_8));
		return c;
	}

	private static byte[] lerChave(IContext contexto, IMendixObject chave) throws Exception {
		if (!Boolean.TRUE.equals(chave.getValue(contexto, "HasContents"))) {
			return null;
		}
		try (InputStream entrada = Core.getFileDocumentContent(contexto, chave)) {
			byte[] dados = entrada.readNBytes(33);
			if (dados.length != 32) {
				throw new GeneralSecurityException("Chave de cifra inválida.");
			}
			return dados;
		}
	}

	/** Escolha que vale só para a sessão e não é gravada: aceite do visitante ou aviso adiado. */
	public static boolean aceite(String sessao, boolean registrar) {
		synchronized (ACEITES) {
			if (registrar) {
				ACEITES.add(sessao);
			}
			return ACEITES.contains(sessao);
		}
	}
}
