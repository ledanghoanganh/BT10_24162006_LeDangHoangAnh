package com.hoanganh.baitap10.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import com.hoanganh.baitap10.dto.CategoryModel;
import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.service.FileStorageService;
import com.hoanganh.baitap10.service.ICategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * CRUD + Tìm kiếm + Phân trang Category dùng Thymeleaf & Thymeleaf Layout Dialect.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class CategoryAdminController {

    private static final String VIEW_LIST_PAGED = "admin/categories/searchpaginated";
    private static final String VIEW_LIST_ALL = "admin/categories/list";
    private static final String VIEW_FORM = "admin/categories/addOrEdit";
    private static final String VIEW_DETAIL = "admin/categories/view";
    private static final String REDIRECT_LIST = "redirect:/admin/categories/searchpaginated";

    private final ICategoryService cateService;
    private final FileStorageService fileStorageService;

    // ===== Danh sách có Tìm kiếm & Phân trang =====
    @RequestMapping({"/categories", "/category/list", "/categories/searchpaginated"})
    public String searchPaginated(
            ModelMap model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page") Optional<Integer> page,
            @RequestParam(name = "size") Optional<Integer> size) {

        int currentPage = Math.max(page.orElse(1), 1);
        int pageSize = Math.max(size.orElse(3), 1);

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("categoryname"));
        Page<Category> resultPage;

        if (StringUtils.hasText(name)) {
            resultPage = cateService.findByNameContaining(name.trim(), pageable);
            model.addAttribute("name", name.trim());
        } else {
            resultPage = cateService.findAll(pageable);
        }

        int totalPages = resultPage.getTotalPages();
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

        model.addAttribute("categoryPage", resultPage);
        return VIEW_LIST_PAGED;
    }

    // ===== Danh sách toàn bộ (không phân trang) =====
    @GetMapping("/categories/list")
    public String listAll(ModelMap model) {
        model.addAttribute("categories", cateService.findAll());
        return VIEW_LIST_ALL;
    }

    // ===== Form thêm mới =====
    @GetMapping({"/category/add", "/categories/add"})
    public String addForm(ModelMap model) {
        CategoryModel cateModel = new CategoryModel();
        cateModel.setIsEdit(false);
        cateModel.setStatus(1);
        model.addAttribute("category", cateModel);
        return VIEW_FORM;
    }

    // ===== Form chỉnh sửa =====
    @GetMapping({"/category/edit", "/categories/edit"})
    public String editByQuery(@RequestParam(value = "id", required = false) Integer id,
                              ModelMap model, RedirectAttributes redirectAttributes) {
        return prepareEdit(id, model, redirectAttributes);
    }

    @GetMapping("/categories/edit/{id}")
    public String editByPath(@PathVariable("id") Integer id,
                             ModelMap model, RedirectAttributes redirectAttributes) {
        return prepareEdit(id, model, redirectAttributes);
    }

    private String prepareEdit(Integer id, ModelMap model, RedirectAttributes redirectAttributes) {
        Category entity = (id != null) ? cateService.findById(id) : null;
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục cần sửa!");
            return REDIRECT_LIST;
        }
        CategoryModel cateModel = new CategoryModel();
        BeanUtils.copyProperties(entity, cateModel, "videos");
        cateModel.setIsEdit(true);
        model.addAttribute("category", cateModel);
        return VIEW_FORM;
    }

    // ===== Xem chi tiết =====
    @GetMapping("/categories/view/{id}")
    public String viewCategory(@PathVariable("id") Integer id, ModelMap model,
                               RedirectAttributes redirectAttributes) {
        Category entity = cateService.findById(id);
        if (entity == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục!");
            return REDIRECT_LIST;
        }
        model.addAttribute("category", entity);
        model.addAttribute("videoCount", entity.getVideos() != null ? entity.getVideos().size() : 0);
        return VIEW_DETAIL;
    }

    // ===== Lưu (Thêm mới / Cập nhật) =====
    @PostMapping({"/categories/saveOrUpdate", "/category/insert", "/categories/insert",
            "/category/update", "/categories/update"})
    public String saveOrUpdate(
            @Valid @ModelAttribute("category") CategoryModel cateModel,
            BindingResult result,
            ModelMap model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return VIEW_FORM;
        }

        String cleanName = cateModel.getCategoryname().trim();
        boolean isEdit = Boolean.TRUE.equals(cateModel.getIsEdit()) && cateModel.getCategoryid() != null;

        try {
            if (isEdit) {
                Category entity = cateService.findById(cateModel.getCategoryid());
                if (entity == null) {
                    redirectAttributes.addFlashAttribute("error", "Danh mục không tồn tại!");
                    return REDIRECT_LIST;
                }
                String fileOld = StringUtils.hasText(entity.getImages()) ? entity.getImages() : "avatar.png";
                entity.setCategoryname(cleanName);
                entity.setStatus(cateModel.getStatus());

                if (cateModel.getImagesFile() != null && !cateModel.getImagesFile().isEmpty()) {
                    fileStorageService.deleteLocalFile(fileOld);
                    entity.setImages(fileStorageService.storeFile(cateModel.getImagesFile(), "", ".png"));
                } else if (StringUtils.hasText(cateModel.getImages())) {
                    entity.setImages(cateModel.getImages().trim());
                } else {
                    entity.setImages(fileOld);
                }
                cateService.update(entity);
                redirectAttributes.addFlashAttribute("message", "Cập nhật danh mục thành công!");
            } else {
                if (cateService.findByCategoryname(cleanName) != null) {
                    model.addAttribute("error", "Danh mục '" + cleanName + "' đã tồn tại!");
                    return VIEW_FORM;
                }
                Category entity = new Category();
                entity.setCategoryname(cleanName);
                entity.setStatus(cateModel.getStatus());

                if (cateModel.getImagesFile() != null && !cateModel.getImagesFile().isEmpty()) {
                    entity.setImages(fileStorageService.storeFile(cateModel.getImagesFile(), "", ".png"));
                } else if (StringUtils.hasText(cateModel.getImages())) {
                    entity.setImages(cateModel.getImages().trim());
                } else {
                    entity.setImages("avatar.png");
                }
                cateService.insert(entity);
                redirectAttributes.addFlashAttribute("message", "Thêm danh mục '" + cleanName + "' thành công!");
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi xử lý ảnh/lưu danh mục: " + e.getMessage());
            return VIEW_FORM;
        }
        return REDIRECT_LIST;
    }

    // ===== Xóa =====
    @GetMapping({"/category/delete", "/categories/delete"})
    public String deleteByQuery(@RequestParam(value = "id", required = false) Integer id,
                                RedirectAttributes redirectAttributes) {
        return doDelete(id, redirectAttributes);
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteByPath(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        return doDelete(id, redirectAttributes);
    }

    private String doDelete(Integer id, RedirectAttributes redirectAttributes) {
        if (id != null) {
            try {
                cateService.delete(id);
                redirectAttributes.addFlashAttribute("message", "Đã xóa danh mục #" + id);
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error",
                        "Không thể xóa danh mục (đang liên kết dữ liệu video): " + e.getMessage());
            }
        }
        return REDIRECT_LIST;
    }
}
