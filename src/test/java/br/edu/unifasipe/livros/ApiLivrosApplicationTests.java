package br.edu.unifasipe.livros;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.edu.unifasipe.livros.repository.LivroRepository;

@SpringBootTest
class ApiLivrosApplicationTests {

    private static final String LIVRO_JSON = """
            {"titulo": "Nome do Livro", "autor": "Autor do Livro",
             "codigoIsbn": "123456", "preco": 54.99, "anoPublicacao": "2025-01-01"}
            """;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private LivroRepository livroRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        livroRepository.deleteAll();
    }

    @Test
    void crudCompletoDeLivros() throws Exception {
        // POST /livros
        String resposta = mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content(LIVRO_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Nome do Livro"))
                .andExpect(jsonPath("$.codigoIsbn").value("123456"))
                .andExpect(jsonPath("$.preco").value(54.99))
                .andExpect(jsonPath("$.anoPublicacao").value("2025-01-01"))
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(resposta.replaceAll(".*\"id\"\\s*:\\s*(\\d+).*", "$1"));

        // GET /livros
        mvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // GET /livros/{id}
        mvc.perform(get("/livros/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autor").value("Autor do Livro"));

        // PUT /livros/{id}
        String atualizado = LIVRO_JSON.replace("Nome do Livro", "Novo Título").replace("54.99", "60.00");
        mvc.perform(put("/livros/" + id).contentType(MediaType.APPLICATION_JSON).content(atualizado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Novo Título"))
                .andExpect(jsonPath("$.preco").value(60.00));

        // DELETE /livros/{id}
        mvc.perform(delete("/livros/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/livros/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void retorna404ParaLivroInexistente() throws Exception {
        mvc.perform(get("/livros/999")).andExpect(status().isNotFound());
        mvc.perform(put("/livros/999").contentType(MediaType.APPLICATION_JSON).content(LIVRO_JSON))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/livros/999")).andExpect(status().isNotFound());
    }

    @Test
    void retorna400QuandoFaltamCampos() throws Exception {
        mvc.perform(post("/livros").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\": \"\"}"))
                .andExpect(status().isBadRequest());
    }
}
