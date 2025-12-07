package com.project.cardapio.controller;

import com.project.cardapio.domain.food.Food;
import com.project.cardapio.domain.food.FoodRequestDTO;
import com.project.cardapio.domain.food.FoodResponseDTO;
import com.project.cardapio.repository.FoodRepository;
import com.project.cardapio.response.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("food")
@Tag(name = "Food", description = "Endpoints para gerenciamento de itens do cardápio")
public class FoodController {

    @Autowired
    private FoodRepository repository;


    @CrossOrigin(origins = "*", allowedHeaders = "*" )
    @PostMapping
    public ResponseEntity<ApiResponse> saveFood(@RequestBody FoodRequestDTO data){
        log.info("Recebendo POST para cadastrar food: {}", data.title());

        Food food = new Food(data);
        repository.save(food);
        log.info("Food cadastrado com ID: {}", food.getId());


        return ResponseEntity.ok(
                ApiResponse.success("Food cadastrado com sucesso!", new FoodResponseDTO(food))
        );
    }

    @CrossOrigin(origins = "*", allowedHeaders = "*" )
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        List<FoodResponseDTO> foodList = repository.findAll()
                .stream()
                .map(FoodResponseDTO::new)
                .toList();

        return ResponseEntity.ok(
                ApiResponse.success("Itens do cardápio encontrados!", foodList)
        );
    }

    @CrossOrigin(origins = "*", allowedHeaders = "*")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateFood(@PathVariable Long id, @RequestBody FoodRequestDTO data) {

        log.info("Iniciando atualização do food ID: {}", id);

        Optional<Food> optionalFood = repository.findById(id);

        if (optionalFood.isEmpty()) {
            log.warn("Tentativa de atualizar food inexistente ID: {}", id);
            return ResponseEntity.status(404).body(
                    ApiResponse.error("Item não encontrado para o id " + id)
            );
        }

        try {
            Food food = optionalFood.get();
            food.setTitle(data.title());
            food.setPrice(data.price());
            food.setImage(data.image());

            Food updatedFood = repository.save(food); //
            log.info("Food ID {} atualizado com sucesso!", id);

            return ResponseEntity.ok(
                    ApiResponse.success("Cardápio atualizado com sucesso!", new FoodResponseDTO(updatedFood))
            );

        } catch (Exception e) {
            log.error("Erro ao salvar food ID {}: {}", id, e.getMessage());
            return ResponseEntity.internalServerError().body(
                    ApiResponse.error("Erro ao salvar alterações.")
            );
        }
    }

    @CrossOrigin(origins = "*", allowedHeaders = "*")
    @DeleteMapping({"/{id}"})
    public ResponseEntity<ApiResponse> deleteFood(@PathVariable Long id){
        try{
            Optional<Food> optionalFood = repository.findById(id);

            if(optionalFood.isEmpty()){
                log.warn("Tentativa de deletar food inexistente ID: {}", id);
                return ResponseEntity.status(400)
                        .body(ApiResponse.error("Item não encontrado para exclusão"));
            }
            repository.deleteById(id);
            log.info("Food {} deletado com sucesso", id);
            return ResponseEntity.ok(ApiResponse.success("Item deletado com sucesso"));

        } catch (Exception e) {
            log.error("Falha ao deletar food {}: {}", id, e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Erro ao excluir item"));
        }
    }
}
