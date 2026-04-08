package br.com.exemplo.compat.support;

import java.util.Map;

/**
 * URLs públicas de exemplo para testes de compatibilidade.
 */
public final class ApiEndpoints {

    private ApiEndpoints() {
    }

    /** JSONPlaceholder — API de demonstração amplamente usada. */
    public static final String JSON_PLACEHOLDER_BASE = "https://jsonplaceholder.typicode.com";

    /** DummyJSON — API pública de exemplo com usuários (contrato semelhante, campos extras). */
    public static final String DUMMYJSON_BASE = "https://dummyjson.com";

    public static final Map<String, String> BASES = Map.of(
            "jsonplaceholder", JSON_PLACEHOLDER_BASE,
            "dummyjson", DUMMYJSON_BASE
    );
}
