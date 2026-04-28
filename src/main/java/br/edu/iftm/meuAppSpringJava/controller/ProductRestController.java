package br.edu.iftm.meuAppSpringJava.controller;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import br.edu.iftm.meuAppSpringJava.model.Product;
import br.edu.iftm.meuAppSpringJava.service.ProductService;
import jakarta.validation.Valid;

@CrossOrigin(origins = "*") // Permite acesso do React
@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * Resposta: 200 OK com o produto, ou 404 Not Found se não existir.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Corpo da Requisição: JSON do produto a ser criado.
     * Resposta: 201 Created com o local do novo recurso e o produto criado.
     * 400 Bad Request se a validação falhar.
     */
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody Product product, BindingResult result) {
        if (result.hasErrors()) {
            // Retorna 400 Bad Request com os erros de validação
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }
        
        productService.saveProduct(product);

        // Cria a URI para o novo recurso (ex: /api/products/5)
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(product.getId())
                .toUri();

        // Retorna 201 Created
        return ResponseEntity.created(location).body(product);
    }

    /**
     * Corpo da Requisição: JSON do produto com as atualizações.
     * Resposta: 200 OK com o produto atualizado.
     * 404 Not Found se o produto não existir.
     * 400 Bad Request se a validação falhar.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody Product productDetails, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }
        try {
            productService.saveProduct(productDetails);
            
            return ResponseEntity.ok(productDetails);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Resposta: 204 No Content se a exclusão for bem-sucedida.
     * 404 Not Found se o produto não existir.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {           
            productService.deleteProductById(id);
            
            // Retorna 204 No Content (sucesso, sem corpo de resposta)
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}