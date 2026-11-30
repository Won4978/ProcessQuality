package com.processquality.controller;
import com.processquality.dto.*;
import com.processquality.service.WorkOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
@Controller @RequiredArgsConstructor
public class WorkOrderController {
    private final WorkOrderService service;
    @GetMapping("/") public String home(org.springframework.security.core.Authentication auth){
        return auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"))?"redirect:/admin":"redirect:/work-orders";
    }
    // 작업번호, EDP, 현재 공정으로 검색하고 10건씩 조회한다.
    @GetMapping("/work-orders")
    public String list(
            @RequestParam(name = "workNo", defaultValue = "") String workNo,
            @RequestParam(name = "edp", defaultValue = "") String edp,
            @RequestParam(name = "departmentId", required = false) Integer departmentId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {
        String workKeyword = workNo.trim();
        String edpKeyword = edp.trim().toUpperCase(java.util.Locale.ROOT);
        WorkOrderPageDTO result = service.searchPage(
                workKeyword, edpKeyword, departmentId, page);

        int firstPage = Math.max(1, result.getCurrentPage() - 2);
        int lastPage = Math.min(result.getTotalPages(), firstPage + 4);
        firstPage = Math.max(1, lastPage - 4);

        model.addAttribute("works", result.getWorks());
        model.addAttribute("workNo", workKeyword);
        model.addAttribute("edp", edpKeyword);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("departments", service.departments());
        model.addAttribute("totalCount", result.getTotalCount());
        model.addAttribute("currentPage", result.getCurrentPage());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("firstPage", firstPage);
        model.addAttribute("lastPage", lastPage);
        model.addAttribute("firstRow", result.getWorks().isEmpty() ? 0 : result.getOffset() + 1);
        model.addAttribute("lastRow", result.getOffset() + result.getWorks().size());
        return "workorder/list";
    }

    @GetMapping("/work-orders/{id}") public String detail(@PathVariable Long id,Model model){
        WorkOrderDTO work=service.findById(id); if(work==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        List<WorkProcessDTO> processes=service.processes(id);
        model.addAttribute("work",work); model.addAttribute("processes",processes); model.addAttribute("active",service.active(id));
        model.addAttribute("defects",service.defects(id)); model.addAttribute("types",service.types());
        return "workorder/detail";
    }
    @PostMapping("/work-orders/{id}/start") public String start(@PathVariable Long id,@RequestParam Long processId, @RequestParam String workerName, RedirectAttributes flash){
        try{service.start(id,processId,workerName);}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/work-orders/"+id;
    }
    @PostMapping("/work-orders/{id}/defects") public String defect(@PathVariable Long id,@RequestParam Long processId,@ModelAttribute DefectDTO defect,RedirectAttributes flash){
        try{service.registerDefect(id,processId,defect);flash.addFlashAttribute("message","不良を登録しました。");}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/work-orders/"+id;
    }
    @PostMapping("/work-orders/{id}/complete") public String complete(@PathVariable Long id,@RequestParam Long processId,RedirectAttributes flash){
        try{service.complete(id,processId);flash.addFlashAttribute("message","工程が完了しました。");}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/work-orders/"+id;
    }
    // 전체 집계, 상세 검색, 작업자 비교는 서로 독립된 조건을 사용한다.
    @GetMapping("/statistics")
    public String statistics(
        @RequestParam(required = false) String searchBy,
        @RequestParam(required = false) String size,
        @RequestParam(required = false) Integer typeId,
        @RequestParam(required = false) Integer workerDepartmentId,
        Model model
    ) {
        List<DepartmentDTO> departments = service.departments();
        List<DefectTypeDTO> types = service.types();
        String mode = "size".equals(searchBy) ? "size" : "defect";
        String selectedSize = "size".equals(mode) && size != null
            && List.of("M4", "M5", "M6").contains(size) ? size : null;
        Integer selectedType = null;
        String detailTitle = null;

        if ("defect".equals(mode) && typeId != null) {
            for (DefectTypeDTO type : types) {
                if (typeId.equals(type.getDefectTypeId())) {
                    selectedType = typeId;
                    detailTitle = type.getDefectName();
                    break;
                }
            }
        } else if (selectedSize != null) {
            detailTitle = selectedSize;
        }

        Integer selectedDepartmentId = null;
        for (DepartmentDTO department : departments) {
            if (department.getDepartmentId().equals(workerDepartmentId)) {
                selectedDepartmentId = workerDepartmentId;
                break;
            }
        }
        if (selectedDepartmentId == null && !departments.isEmpty()) {
            selectedDepartmentId = departments.get(0).getDepartmentId();
        }

        model.addAttribute("overallRows", service.processStatistics(null, null));
        model.addAttribute("overallSummary", service.productStatistics(null, null));
        model.addAttribute("detailTitle", detailTitle);
        if (detailTitle != null) {
            model.addAttribute("detailRows", service.processStatistics(selectedSize, selectedType));
            model.addAttribute("detailSummary", service.productStatistics(selectedSize, selectedType));
        }
        model.addAttribute("workerRows", selectedDepartmentId == null
            ? List.of() : service.workerStatistics(selectedDepartmentId));
        model.addAttribute("departments", departments);
        model.addAttribute("types", types);
        model.addAttribute("searchBy", mode);
        model.addAttribute("size", selectedSize);
        model.addAttribute("typeId", selectedType);
        model.addAttribute("workerDepartmentId", selectedDepartmentId);
        return "statistics/index";
    }
}
