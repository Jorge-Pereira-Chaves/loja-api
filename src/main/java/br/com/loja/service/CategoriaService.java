package br.com.loja.service;

import br.com.loja.dto.CategoriaDto;
import br.com.loja.model.Categoria;
import br.com.loja.repository.CategoriaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional(readOnly = true)
public class CategoriaService {
    private final CategoriaRepository categorias;

    public CategoriaService(CategoriaRepository categorias) {
        this.categorias = categorias;
    }

    @Transactional
    public CategoriaDto.Response criar(CategoriaDto.Request request) {
        return resposta(categorias.save(new Categoria(request.nome().strip())));
    }

    public List<CategoriaDto.Response> listar() {
        return categorias.findAll(Sort.by("id")).stream().map(CategoriaService::resposta).toList();
    }

    public CategoriaDto.Response buscar(Long id) {
        return resposta(encontrar(id));
    }

    Categoria encontrar(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Categoria não encontrada."));
    }

    static CategoriaDto.Response resposta(Categoria categoria) {
        return new CategoriaDto.Response(categoria.getId(), categoria.getNome());
    }
}
