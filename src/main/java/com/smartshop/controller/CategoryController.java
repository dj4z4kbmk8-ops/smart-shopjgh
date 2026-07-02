package com.smartshop.controller;

import com.smartshop.entity.Category;
import com.smartshop.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 分类管理控制器（仅管理员可访问）
 */
@Controller
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    /** 分类列表 */
    @GetMapping("/list")
    public String list(Model model) {
        List<Category> list = categoryService.findAll();
        model.addAttribute("categories", list);
        return "category/list";
    }

    /** 跳转到新增页 */
    @GetMapping("/add")
    public String addPage() {
        return "category/add";
    }

    /** 新增提交 */
    @PostMapping("/add")
    public String add(Category category, RedirectAttributes ra) {
        categoryService.insert(category);
        ra.addFlashAttribute("msg", "分类添加成功！");
        return "redirect:/category/list";
    }

    /** 跳转到编辑页 */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Category category = categoryService.findById(id);
        model.addAttribute("category", category);
        return "category/edit";
    }

    /** 编辑提交 */
    @PostMapping("/edit")
    public String edit(Category category, RedirectAttributes ra) {
        categoryService.update(category);
        ra.addFlashAttribute("msg", "分类修改成功！");
        return "redirect:/category/list";
    }

    /** 删除 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        categoryService.deleteById(id);
        ra.addFlashAttribute("msg", "分类删除成功！");
        return "redirect:/category/list";
    }
}
