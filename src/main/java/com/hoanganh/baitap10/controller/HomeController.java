package com.hoanganh.baitap10.controller;

import java.util.List;

import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.service.ICategoryService;
import com.hoanganh.baitap10.service.IProductService;
import com.hoanganh.baitap10.service.IUserService;
import com.hoanganh.baitap10.service.IVideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ICategoryService categoryService;
    private final IVideoService videoService;
    private final IUserService userService;
    private final IProductService productService;

    @RequestMapping(value = {"/", "/home"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String home(@RequestParam(value = "search", required = false) String search, Model model) {
        List<Category> list = (search != null && !search.isBlank())
                ? categoryService.searchByName(search.trim())
                : categoryService.findAll();

        model.addAttribute("listcate", list);
        model.addAttribute("searchKeyword", search);
        model.addAttribute("latestVideos", videoService.findTop10Latest());
        model.addAttribute("userCount", userService.count());
        model.addAttribute("productCount", productService.countProducts());
        return "home";
    }

    @GetMapping({"/dashboard", "/admin/dashboard"})
    public String adminDashboard(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("productCount", productService.countProducts());
        model.addAttribute("categoryCount", categoryService.count());
        model.addAttribute("videoCount", videoService.findAll().size());
        return "admin/dashboard";
    }

    @GetMapping("/admin/products")
    public String adminProducts() {
        return "redirect:/products";
    }

    @GetMapping("/users")
    public String usersRedirect() {
        return "redirect:/admin/users";
    }

    @RequestMapping(value = {"/admin/home", "/manager/home"}, method = {RequestMethod.GET, RequestMethod.POST})
    public String adminHome() {
        return "redirect:/admin/dashboard";
    }
}