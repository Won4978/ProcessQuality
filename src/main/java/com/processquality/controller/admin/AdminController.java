package com.processquality.controller.admin;

import com.processquality.dto.ProductDTO;
import com.processquality.dto.WorkProcessDTO;
import com.processquality.service.ProductService;
import com.processquality.service.WorkOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
    private final ProductService productService;
    private final WorkOrderService workOrderService;

    // 현재 공정에 투입되어 있는 작업을 부서별로 표시한다.
    @GetMapping
    public String index(Model model) {
        List<WorkProcessDTO> active = workOrderService.findActiveProcesses();
        Map<String, List<WorkProcessDTO>> processGroups = new LinkedHashMap<>();
        for (String department : List.of("FLUTE", "THREAD", "CHAMFER", "INSPECTION")) {
            processGroups.put(department, active.stream()
                    .filter(p -> department.equals(p.getDepartmentName())).toList());
        }
        model.addAttribute("processGroups", processGroups);
        model.addAttribute("activeCount", active.size());
        model.addAttribute("waitingCount", active.stream()
                .filter(p -> "WAITING".equals(p.getStatus())).count());
        model.addAttribute("workingCount", active.stream()
                .filter(p -> "IN_PROGRESS".equals(p.getStatus())).count());
        model.addAttribute("completedCount", workOrderService.findAll().stream()
                .filter(w -> "COMPLETED".equals(w.getStatus())).count());
        model.addAttribute("products", productService.findAll());
        return "admin/index";
    }

    // 제품 등록 및 EDP 검색은 별도 화면에서 처리한다.
    @GetMapping("/products")
    public String products(@RequestParam(name = "edp", defaultValue = "") String edp,
                           @RequestParam(name = "editId", required = false) Long editId, Model model) {
        List<ProductDTO> all = productService.findAll();
        model.addAttribute("products", edp.isBlank() ? all : productService.searchByEdp(edp));
        model.addAttribute("totalCount", all.size());
        model.addAttribute("edp", edp.trim());
        if (editId != null) {
            ProductDTO editProduct = productService.findById(editId);
            if (editProduct != null) model.addAttribute("editProduct", editProduct);
            else model.addAttribute("error", "製品が存在しません。");
        }
        return "admin/products";
    }

    @PostMapping("/products")
    public String product(@RequestParam String edp, @RequestParam String size, RedirectAttributes flash) {
        try {
            productService.register(edp, size);
            flash.addFlashAttribute("message", "製品を登録しました。");
        } catch (DuplicateKeyException e) {
            flash.addFlashAttribute("error", "EDPが重複しています。");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id, @RequestParam String edp,
                              @RequestParam String size, RedirectAttributes flash) {
        try {
            productService.update(id, edp, size);
            flash.addFlashAttribute("message", "製品を修正しました。");
        } catch (DuplicateKeyException e) {
            flash.addFlashAttribute("error", "EDPが重複しています。");
            return "redirect:/admin/products?editId=" + id;
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/products?editId=" + id;
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes flash) {
        try {
            productService.delete(id);
            flash.addFlashAttribute("message", "製品を削除しました。");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/work-orders/{id}/delete")
    public String deleteWork(@PathVariable Long id, RedirectAttributes flash) {
        try {
            workOrderService.delete(id);
            flash.addFlashAttribute("message", "作業と関連する不良・工程履歴を削除しました。");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/work-orders")
    public String work(@RequestParam Long productId,
                       @RequestParam Integer quantity, RedirectAttributes flash) {
        try {
            String workNo = workOrderService.create(productId, quantity);
            flash.addFlashAttribute("message", "作業番号 " + workNo + " を発行し、溝加工へ投入しました。");
        } catch (DuplicateKeyException e) {
            flash.addFlashAttribute("error", "作業番号が重複しています。");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }
}
