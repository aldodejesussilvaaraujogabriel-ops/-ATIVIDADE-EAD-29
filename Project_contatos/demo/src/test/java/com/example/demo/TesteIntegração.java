package com.example.demo;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// Importações estáticas importantes para o MockMvc construir a requisição e validar o resultado
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@SpringBootTest
@AutoConfiguration
public class TesteIntegração {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private Repository_feed repositoryFeed;

    @Test
    public void deveAbrirPaginaDeContatoComSucesso() throws Exception {
        // Testa se a rota GET "/contato" carrega e aponta para a view "contatos" com status 200 (OK)
        mockMvc.perform(get("/contato"))
                .andExpect(status().isOk())
                .andExpect(view().name("contatos"));
    }

    @Test
    public void deveSalvarDadosERedirecionarAoEnviarContato() throws Exception {
        // 1. Simula o comportamento do banco: quando o JPA salvar qualquer entidade Feed, retorna um novo Feed com ID.
        Feed feedSimulado = new Feed();
        feedSimulado.setId(1L);
        Mockito.when(repositoryFeed.save(Mockito.any(Feed.class))).thenReturn(feedSimulado);

        // 2. Faz a requisição POST simulando o preenchimento exato dos inputs do seu formulário HTML
        mockMvc.perform(post("/contato/enviar")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED) // Define o formato como envio de formulário tradicional
                .param("nome", "Rodrigo Silva")
                .param("email", "rodrigo@email.com")
                .param("mensagem", "Excelente site, o design ficou incrível!")
                .param("avaliacao", "5"))
                
                // 3. Verifica se o controller respondeu com um Redirecionamento (HTTP 302) para a rota "/contato"
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contato"));

        // 4. Garante que o método do repositório realmente foi acionado uma vez durante a requisição
        Mockito.verify(repositoryFeed, Mockito.times(1)).save(Mockito.any(Feed.class));
    }
}