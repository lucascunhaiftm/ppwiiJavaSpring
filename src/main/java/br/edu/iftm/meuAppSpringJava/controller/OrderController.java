package br.edu.iftm.meuAppSpringJava.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;

import br.edu.iftm.meuAppSpringJava.model.Order;
import br.edu.iftm.meuAppSpringJava.service.OrderService;
import br.edu.iftm.meuAppSpringJava.service.ProductService;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "order/index"; // lista de pedidos
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("order", new Order());
        model.addAttribute("products", productService.getAllProducts());
        return "order/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Order order, BindingResult bindingResult, Model model) {
        try{
            orderService.saveOrder(order);
        } catch(IllegalStateException e){
            model.addAttribute("order", order);
            model.addAttribute("products", productService.getAllProducts());
            bindingResult.addError(new ObjectError("order", e.getMessage()));
            return "order/form";
        }
        return "redirect:/order";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderByID(id)
                .orElseThrow(() ->new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));
        model.addAttribute("order", order);
        model.addAttribute("products", productService.getAllProducts());
        return "order/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        orderService.deleteOrderById(id);
        return "redirect:/order";
    }
}
