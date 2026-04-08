package br.com.exemplo.compat.steps;

import br.com.exemplo.compat.support.ApiEndpoints;
import io.qameta.allure.Attachment;
import io.qameta.allure.Step;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CompatibilitySteps {

    private Response respostaPrimaria;
    private Response respostaSecundaria;
    private String caminhoJsonPrimario;
    private String caminhoJsonSecundario;

    @Dado("a API base {string}")
    public void aApiBase(String nomeBase) {
        String base = ApiEndpoints.BASES.get(nomeBase.toLowerCase());
        if (base == null) {
            throw new IllegalArgumentException("Base desconhecida: " + nomeBase
                    + ". Use: " + ApiEndpoints.BASES.keySet());
        }
        given().baseUri(base);
    }

    @Quando("consulto o usuário de id {int} em {string} com caminho JSON {string}")
    public void consultoUsuarioComCaminho(int id, String nomeBase, String jsonPathRoot) {
        Response r = executarGetUsuario(id, nomeBase);
        if ("jsonplaceholder".equalsIgnoreCase(nomeBase)) {
            respostaPrimaria = r;
            caminhoJsonPrimario = jsonPathRoot;
        } else if ("dummyjson".equalsIgnoreCase(nomeBase)) {
            respostaSecundaria = r;
            caminhoJsonSecundario = jsonPathRoot;
        } else {
            throw new IllegalArgumentException("Defina resposta primária/secundária para: " + nomeBase);
        }
    }

    @Quando("consulto o usuário de id {int} em {string}")
    public void consultoUsuario(int id, String nomeBase) {
        consultoUsuarioComCaminho(id, nomeBase, "");
    }

    @Entao("ambas as respostas devem expor os campos de contrato {string}")
    public void ambasDevemTerCampos(String camposCsv) {
        List<String> esperados = List.of(camposCsv.split("\\s*,\\s*"));
        JsonPath jp1 = respostaPrimaria.jsonPath();
        JsonPath jp2 = respostaSecundaria.jsonPath();

        Map<String, ?> obj1 = extrairMapa(jp1, caminhoJsonPrimario);
        Map<String, ?> obj2 = extrairMapa(jp2, caminhoJsonSecundario);

        for (String campo : esperados) {
            assertTrue(obj1.containsKey(campo), "Primário deve ter campo: " + campo);
            assertTrue(obj2.containsKey(campo), "Secundário deve ter campo: " + campo);
            assertNotNull(obj1.get(campo), "Primário campo não nulo: " + campo);
            assertNotNull(obj2.get(campo), "Secundário campo não nulo: " + campo);
        }
    }

    @Entao("os tipos dos campos de contrato devem ser compatíveis: id numérico e email texto")
    public void tiposCompativeis() {
        JsonPath jp1 = respostaPrimaria.jsonPath();
        JsonPath jp2 = respostaSecundaria.jsonPath();
        Map<String, ?> u1 = extrairMapa(jp1, caminhoJsonPrimario);
        Map<String, ?> u2 = extrairMapa(jp2, caminhoJsonSecundario);

        assertTrue(u1.get("id") instanceof Number, "id primário deve ser numérico");
        assertTrue(u2.get("id") instanceof Number, "id secundário deve ser numérico");
        assertTrue(u1.get("email") instanceof String, "email primário deve ser texto");
        assertTrue(u2.get("email") instanceof String, "email secundário deve ser texto");
    }

    @Quando("obtenho o usuário id {int} e o usuário id {int} em {string}")
    public void obtenhoDoisUsuariosMesmaApi(int id1, int id2, String nomeBase) {
        respostaPrimaria = executarGetUsuario(id1, nomeBase);
        respostaSecundaria = executarGetUsuario(id2, nomeBase);
        caminhoJsonPrimario = "";
        caminhoJsonSecundario = "";
    }

    @Entao("a estrutura de chaves de primeiro nível deve ser idêntica entre as duas respostas")
    public void estruturaChavesIdentica() {
        JsonPath jp1 = respostaPrimaria.jsonPath();
        JsonPath jp2 = respostaSecundaria.jsonPath();
        @SuppressWarnings("unchecked")
        Map<String, ?> m1 = jp1.getMap("$");
        @SuppressWarnings("unchecked")
        Map<String, ?> m2 = jp2.getMap("$");
        Set<String> k1 = new HashSet<>(m1.keySet());
        Set<String> k2 = new HashSet<>(m2.keySet());
        assertEquals(k1, k2, "Mesma API deve manter o mesmo conjunto de chaves entre recursos do mesmo tipo");
    }

    @Step("GET /users/{id} em {nomeBase}")
    private Response executarGetUsuario(int id, String nomeBase) {
        String base = ApiEndpoints.BASES.get(nomeBase.toLowerCase());
        Response r = given()
                .baseUri(base)
                .when()
                .get("/users/" + id)
                .then()
                .statusCode(200)
                .extract()
                .response();
        anexarCorpoJson(r.getBody().asPrettyString());
        return r;
    }

    @Attachment(value = "Corpo JSON da resposta", type = "application/json")
    private String anexarCorpoJson(String body) {
        return body;
    }

    private static Map<String, ?> extrairMapa(JsonPath jsonPath, String root) {
        if (root == null || root.isBlank()) {
            return jsonPath.getMap("$");
        }
        return jsonPath.getMap(root);
    }
}
