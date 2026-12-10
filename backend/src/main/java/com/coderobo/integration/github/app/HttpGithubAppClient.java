package com.coderobo.integration.github.app;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.coderobo.common.exception.ApiException;

@Component
@Profile("!test")
public class HttpGithubAppClient implements GithubAppClient {

	private static final String API = "https://api.github.com";
	private static final int MAX_PAGES = 10;

	private final GithubAppProperties properties;
	private final ObjectMapper mapper;
	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

	public HttpGithubAppClient(GithubAppProperties properties, ObjectMapper mapper) {
		this.properties = properties;
		this.mapper = mapper;
	}

	@Override
	public Installation getInstallation(long installationId) {
		JsonNode node = get("/app/installations/" + installationId, appJwt());
		Map<String, String> permissions = new LinkedHashMap<>();
		node.path("permissions").properties().forEach(entry -> permissions.put(entry.getKey(), entry.getValue().asText()));
		return new Installation(node.path("id").asLong(), node.path("account").path("login").asText(""),
				node.path("account").path("type").asText(""), permissions);
	}

	@Override
	public List<Repo> listRepositories(long installationId) {
		String token = installationToken(installationId);
		List<Repo> repos = new ArrayList<>();
		for (int page = 1; page <= MAX_PAGES; page++) {
			JsonNode node = get("/installation/repositories?per_page=100&page=" + page, token);
			JsonNode items = node.path("repositories");
			items.forEach(item -> repos.add(toRepo(item)));
			if (items.size() < 100) {
				break;
			}
		}
		return repos;
	}

	@Override
	public Optional<Repo> findRepository(long installationId, String owner, String name) {
		return listRepositories(installationId).stream()
				.filter(repo -> repo.owner().equalsIgnoreCase(owner) && repo.name().equalsIgnoreCase(name))
				.findFirst();
	}

	private static Repo toRepo(JsonNode item) {
		return new Repo(item.path("id").asLong(), item.path("owner").path("login").asText(""), item.path("name").asText(""),
				item.path("default_branch").asText("main"), item.path("private").asBoolean(false));
	}

	private String installationToken(long installationId) {
		JsonNode node = send(request("/app/installations/" + installationId + "/access_tokens", appJwt())
				.POST(HttpRequest.BodyPublishers.noBody()).build());
		String token = node.path("token").asText("");
		if (token.isBlank()) {
			throw unavailable();
		}
		return token;
	}

	private JsonNode get(String path, String bearer) {
		return send(request(path, bearer).GET().build());
	}

	private HttpRequest.Builder request(String path, String bearer) {
		return HttpRequest.newBuilder()
				.uri(URI.create(API + path))
				.header("Authorization", "Bearer " + bearer)
				.header("Accept", "application/vnd.github+json")
				.header("X-GitHub-Api-Version", "2022-11-28")
				.timeout(Duration.ofSeconds(20));
	}

	private JsonNode send(HttpRequest request) {
		try {
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() == 404) {
				throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "GITHUB_INSTALLATION_NOT_FOUND",
						"GitHub could not find that installation of the app.");
			}
			if (response.statusCode() / 100 != 2) {
				throw unavailable();
			}
			return mapper.readTree(response.body());
		}
		catch (ApiException exception) {
			throw exception;
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw unavailable();
		}
		catch (Exception exception) {
			throw unavailable();
		}
	}

	private static ApiException unavailable() {
		return new ApiException(HttpStatus.BAD_GATEWAY, "GITHUB_UNAVAILABLE", "GitHub could not be reached or rejected the app credentials.");
	}

	String appJwt() {
		if (!properties.isConfigured()) {
			throw new ApiException(HttpStatus.CONFLICT, "GITHUB_APP_NOT_CONFIGURED", "The GitHub App is not configured on this server.");
		}
		try {
			long now = Instant.now().getEpochSecond();
			String header = base64Url("{\"alg\":\"RS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
			String payload = base64Url(("{\"iat\":" + (now - 60) + ",\"exp\":" + (now + 540) + ",\"iss\":\""
					+ properties.getAppId() + "\"}").getBytes(StandardCharsets.UTF_8));
			Signature signature = Signature.getInstance("SHA256withRSA");
			signature.initSign(privateKey());
			signature.update((header + "." + payload).getBytes(StandardCharsets.UTF_8));
			return header + "." + payload + "." + base64Url(signature.sign());
		}
		catch (ApiException exception) {
			throw exception;
		}
		catch (Exception exception) {
			throw new ApiException(HttpStatus.CONFLICT, "GITHUB_APP_NOT_CONFIGURED", "The GitHub App private key is not valid.");
		}
	}

	private PrivateKey privateKey() throws Exception {
		String pem = properties.getPrivateKey();
		boolean pkcs1 = pem.contains("BEGIN RSA PRIVATE KEY");
		byte[] der = Base64.getMimeDecoder().decode(pem.replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", ""));
		return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(pkcs1 ? wrapPkcs1(der) : der));
	}

	/** GitHub issues PKCS#1 keys; the JDK only reads PKCS#8, so wrap the key in the PKCS#8 envelope. */
	private static byte[] wrapPkcs1(byte[] pkcs1) {
		byte[] algorithm = { 0x30, 0x0d, 0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01,
				0x05, 0x00 };
		ByteArrayOutputStream body = new ByteArrayOutputStream();
		body.writeBytes(new byte[] { 0x02, 0x01, 0x00 });
		body.writeBytes(algorithm);
		body.writeBytes(der(0x04, pkcs1));
		return der(0x30, body.toByteArray());
	}

	private static byte[] der(int tag, byte[] content) {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		out.write(tag);
		int length = content.length;
		if (length < 128) {
			out.write(length);
		}
		else if (length < 256) {
			out.write(0x81);
			out.write(length);
		}
		else if (length < 65536) {
			out.write(0x82);
			out.write(length >> 8);
			out.write(length & 0xff);
		}
		else {
			out.write(0x83);
			out.write(length >> 16);
			out.write((length >> 8) & 0xff);
			out.write(length & 0xff);
		}
		out.writeBytes(content);
		return out.toByteArray();
	}

	private static String base64Url(byte[] bytes) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

}
