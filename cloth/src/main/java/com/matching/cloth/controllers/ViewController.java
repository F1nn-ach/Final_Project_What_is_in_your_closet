package com.matching.cloth.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpSession;

@Controller
public class ViewController {

    // Keep root-level URLs working with the current page controllers.
    @GetMapping("/list-item")
    public ModelAndView listClothes(HttpSession session) {
        return new ModelAndView("redirect:/cloth/list");
    }

    @GetMapping("/add-item")
    public ModelAndView getAddClothPage(HttpSession session) {
        return new ModelAndView("redirect:/cloth/add");
    }

    @GetMapping("/matching-item")
    public ModelAndView getMatchingPage(HttpSession session) {
        return new ModelAndView("redirect:/api/matching/page");
    }
}
