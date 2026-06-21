package br.unipar.adotepetbackend;

import br.unipar.adotepetbackend.config.JwtUtil;
import br.unipar.adotepetbackend.domain.entity.Pet;
import br.unipar.adotepetbackend.domain.entity.Usuario;
import br.unipar.adotepetbackend.repository.InteresseRepository;
import br.unipar.adotepetbackend.repository.PetRepository;
import br.unipar.adotepetbackend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@Transactional
class InteresseIntegrationTest {

    @Autowired WebApplicationContext wac;
    @Autowired JwtUtil jwtUtil;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired PetRepository petRepository;
    @Autowired InteresseRepository interesseRepository;
    @Autowired PasswordEncoder passwordEncoder;

    private MockMvc mvc;

    private Usuario adotante;
    private Usuario protetor;
    private Pet pet;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(springSecurity())
                .build();

        interesseRepository.deleteAll();
        petRepository.deleteAll();
        usuarioRepository.deleteAll();

        adotante = criarUsuario("adotante@test.com", "Adotante", "adotante");
        protetor = criarUsuario("protetor@test.com", "Protetor", "protetor");
        pet = criarPet(protetor, "Rex");
    }

    // ── Ciclo 1: adotante demonstra interesse num pet ─────────────────────────

    @Test
    void adotante_pode_demonstrar_interesse_num_pet() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Interesse enviado"));
    }

    // ── Ciclo 2: duplicata é bloqueada (409) ─────────────────────────────────

    @Test
    void segunda_demonstracao_de_interesse_no_mesmo_pet_retorna_409() throws Exception {
        String token = tokenPara(adotante);

        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());
    }

    // ── Ciclo 3: dono do pet não pode se interessar (400) ────────────────────

    @Test
    void protetor_nao_pode_demonstrar_interesse_no_proprio_pet() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(protetor)))
                .andExpect(status().isBadRequest());
    }

    // ── Ciclo 4: protetor lista interesses recebidos ─────────────────────────

    @Test
    void protetor_lista_interesses_recebidos_do_seu_pet() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/interesses/recebidos")
                        .header("Authorization", "Bearer " + tokenPara(protetor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].pet_nome").value("Rex"))
                .andExpect(jsonPath("$[0].status").value("pendente"));
    }

    // ── Ciclo 5: protetor aceita interesse ───────────────────────────────────

    @Test
    void protetor_aceita_interesse_e_status_vira_aceito() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk());

        Integer interesseId = interesseRepository.findAll().get(0).getId();

        mvc.perform(put("/api/interesses/{id}/aceitar", interesseId)
                        .header("Authorization", "Bearer " + tokenPara(protetor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Deu match!"));
    }

    // ── Ciclo 6: protetor recusa interesse ───────────────────────────────────

    @Test
    void protetor_recusa_interesse_e_status_vira_recusado() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk());

        Integer interesseId = interesseRepository.findAll().get(0).getId();

        mvc.perform(put("/api/interesses/{id}/recusar", interesseId)
                        .header("Authorization", "Bearer " + tokenPara(protetor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Interesse recusado"));
    }

    // ── Ciclo 7: adotante vê seus interesses enviados ────────────────────────

    @Test
    void adotante_ve_seus_interesses_enviados() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk());

        mvc.perform(get("/api/interesses/meus")
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].pet_nome").value("Rex"))
                .andExpect(jsonPath("$[0].status").value("pendente"));
    }

    // ── Ciclo 8: intruso não pode aceitar/recusar (403) ──────────────────────

    @Test
    void usuario_sem_permissao_nao_pode_aceitar_interesse_alheio() throws Exception {
        mvc.perform(post("/api/interesses/{petId}", pet.getId())
                        .header("Authorization", "Bearer " + tokenPara(adotante)))
                .andExpect(status().isOk());

        Integer interesseId = interesseRepository.findAll().get(0).getId();

        Usuario intruso = criarUsuario("intruso@test.com", "Intruso", "adotante");

        mvc.perform(put("/api/interesses/{id}/aceitar", interesseId)
                        .header("Authorization", "Bearer " + tokenPara(intruso)))
                .andExpect(status().isForbidden());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String tokenPara(Usuario usuario) {
        return jwtUtil.gerarToken(usuario.getEmail());
    }

    private Usuario criarUsuario(String email, String nome, String tipo) {
        Usuario u = new Usuario();
        u.setEmail(email);
        u.setNome(nome);
        u.setSenha(passwordEncoder.encode("senha123"));
        u.setTipoUsuario(tipo);
        u.setCidade("Londrina");
        return usuarioRepository.save(u);
    }

    private Pet criarPet(Usuario dono, String nome) {
        Pet p = new Pet();
        p.setNome(nome);
        p.setEspecie("Cachorro");
        p.setPorte("medio");
        p.setSexo("M");
        p.setCastrado(true);
        p.setVacinado(true);
        p.setIdadeEstimada("2 anos");
        p.setCidade("Londrina");
        p.setUsuario(dono);
        return petRepository.save(p);
    }
}
