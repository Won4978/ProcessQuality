package com.processquality.controller;
import com.processquality.dto.SignupDTO;
import com.processquality.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
@Controller @RequiredArgsConstructor @RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;
    @GetMapping("/login") public String login(){ return "member/login"; }
    @GetMapping("/signup") public String signup(Model model){ model.addAttribute("form",new SignupDTO()); return "member/signup"; }
    @PostMapping("/signup") public String register(@Valid @ModelAttribute("form") SignupDTO form, BindingResult binding, Model model){
        if(binding.hasErrors()){model.addAttribute("error","ID・氏名・パスワードの入力内容を確認してください（パスワード8文字以上）。"); return "member/signup";}
        try{memberService.register(form); return "redirect:/members/login?registered";}
        catch(DuplicateKeyException e){model.addAttribute("error","このIDは既に使用されています。");}
        catch(IllegalArgumentException e){model.addAttribute("error",e.getMessage());}
        return "member/signup";
    }
}
