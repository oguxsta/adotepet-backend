package br.unipar.adotepetbackend.util;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Service
public class GeocodingService {

    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    public double[] geocodificar(String bairro, String cidade) {
        try {
            // Antes: só trocava espaço por '+' e não fazia encode de acentos
            // (ã, ç, é...), o que quebrava a busca para a maioria dos bairros
            // brasileiros e fazia o pet cair em lat=0, lng=0 (no meio do
            // Atlântico) sempre que a geocodificação falhava silenciosamente.
            String queryBruta = bairro + ", " + cidade + ", Brasil";
            String query = URLEncoder.encode(queryBruta, StandardCharsets.UTF_8);
            String url = "https://nominatim.openstreetmap.org/search?q="
                    + query + "&format=json&limit=1";

            Request request = new Request.Builder()
                    .url(url)
                    .header("User-Agent", "AdotePet/1.0")
                    .build();

            try (Response response = http.newCall(request).execute()) {
                if (response.body() == null) return new double[]{0, 0};
                JsonNode arr = mapper.readTree(response.body().string());
                if (arr.isEmpty()) return new double[]{0, 0};
                double lat = arr.get(0).get("lat").asDouble();
                double lng = arr.get(0).get("lon").asDouble();
                return new double[]{lat, lng};
            }
        } catch (Exception e) {
            return new double[]{0, 0};
        }
    }
}