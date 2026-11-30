package com.processquality.controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;
// 헤더에 공통 로그인 정보 전달
@ControllerAdvice(annotations=Controller.class)
public class CommonControllerAdvice {
    @ModelAttribute
    public void common(Authentication auth,Model model){
        boolean logged=auth!=null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
        model.addAttribute("viewer",logged?auth.getName():null);
        model.addAttribute("isAdmin",logged && auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")));
    }
}
