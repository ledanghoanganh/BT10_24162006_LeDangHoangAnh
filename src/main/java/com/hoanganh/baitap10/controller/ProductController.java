package com.hoanganh.baitap10.controller;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hoanganh.baitap10.dto.ProductDTO;
import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.security.CustomUserDetails;
import com.hoanganh.baitap10.service.ICategoryService;
import com.hoanganh.baitap10.service.IProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final UserRepository userRepository;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "id", required = false) Integer legacyCategoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            Model model) {
        Integer activeCategoryId = (categoryId != null) ? categoryId : legacyCategoryId;
        int currentPage = Math.max(page, 1);
        int pageSize = Math.max(size, 1);
        Page<ProductDTO> productPage = productService.findAll(keyword, activeCategoryId, currentPage - 1, pageSize);

        int totalPages = productPage.getTotalPages();
        if (totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            if (totalPages > 5) {
                if (end == totalPages) {
                    start = Math.max(1, end - 4);
                } else if (start == 1) {
                    end = Math.min(totalPages, start + 4);
                }
            }
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end).boxed().toList();
            model.addAttribute("pageNumbers", pageNumbers);
        }

        Category selectedCategory = (activeCategoryId != null) ? categoryService.findById(activeCategoryId) : null;
        model.addAttribute("productPage", productPage);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategoryId", activeCategoryId);
        model.addAttribute("selectedCategory", selectedCategory);
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", pageSize);
        model.addAttribute("totalProducts", productPage.getTotalElements());
        return "products/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("productDTO", new ProductDTO());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("mode", "create");
        return "products/form";
    }

    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute("productDTO") ProductDTO dto,
            BindingResult result,
            @RequestParam(required = false) MultipartFile image,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("mode", "create");
            return "products/form";
        }
        try {
            Integer ownerId = resolveCurrentUserId(authentication);
            productService.create(dto, image, ownerId);
            redirect.addFlashAttribute("success", "Tạo sản phẩm thành công!");
            return "redirect:/products";
        } catch (Exception e) {
            result.reject("product.error", e.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("mode", "create");
            return "products/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {
        ProductDTO dto = productService.findById(id);
        if (!canModify(dto, authentication)) {
            redirect.addFlashAttribute("error", "Bạn không có quyền chỉnh sửa sản phẩm này!");
            return "redirect:/access-denied";
        }
        model.addAttribute("productDTO", dto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("mode", "edit");
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(
            @PathVariable Long id,
            @Valid @ModelAttribute("productDTO") ProductDTO dto,
            BindingResult result,
            @RequestParam(required = false) MultipartFile image,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {
        ProductDTO existing = productService.findById(id);
        if (!canModify(existing, authentication)) {
            return "redirect:/access-denied";
        }
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("mode", "edit");
            return "products/form";
        }
        try {
            productService.update(id, dto, image);
            redirect.addFlashAttribute("success", "Cập nhật sản phẩm #" + id + " thành công!");
            return "redirect:/products";
        } catch (Exception e) {
            result.reject("product.error", e.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("mode", "edit");
            return "products/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirect) {
        ProductDTO existing = productService.findById(id);
        if (!canModify(existing, authentication)) {
            return "redirect:/access-denied";
        }
        productService.delete(id);
        redirect.addFlashAttribute("success", "Đã xóa sản phẩm #" + id + "!");
        return "redirect:/products";
    }

    private Integer resolveCurrentUserId(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails cud) {
            return cud.getId();
        }
        if (authentication != null) {
            User user = userRepository.findByUsernameOrEmailWithRole(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Không tìm thấy tài khoản hiện tại"));
            return user.getId();
        }
        throw new IllegalStateException("Chưa đăng nhập");
    }

    private boolean canModify(ProductDTO dto, Authentication authentication) {
        if (authentication == null || dto == null) {
            return false;
        }
        boolean isAdminOrManager = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MANAGER".equals(a.getAuthority()));
        if (isAdminOrManager) {
            return true;
        }
        Integer currentId = resolveCurrentUserId(authentication);
        return dto.getUserId() != null && dto.getUserId().equals(currentId);
    }
}
