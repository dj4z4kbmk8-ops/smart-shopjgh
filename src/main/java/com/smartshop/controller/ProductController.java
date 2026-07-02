package com.smartshop.controller;

import com.github.pagehelper.PageInfo;
import com.smartshop.entity.Category;
import com.smartshop.entity.Product;
import com.smartshop.service.CategoryService;
import com.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.annotation.Resource;
import java.beans.PropertyEditorSupport;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Value("${upload.path}")
    private String uploadPath;

    @Resource
    private ProductService productService;

    @Resource
    private CategoryService categoryService;

    /**
     * 注册日期绑定器：自动将 yyyy-MM-dd 格式字符串转为 Date，空字符串转为 null
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        dateFormat.setLenient(false);
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(dateFormat.parse(text.trim()));
                } catch (Exception e) {
                    setValue(null);
                }
            }
        });
    }

    @GetMapping("/list")
    public String list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "3") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer catId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            Model model) {

        PageInfo<Product> pageInfo = productService.findByCondition(
                pageNum, pageSize, name, catId, minPrice, maxPrice);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("page", pageInfo);
        model.addAttribute("categories", categories);
        model.addAttribute("name", name);
        model.addAttribute("catId", catId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "product/list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "product/add";
    }

    @PostMapping("/add")
    public String add(Product product,
                      @RequestParam(value = "photo", required = false) MultipartFile photo,
                      RedirectAttributes ra) {
        if (photo != null && !photo.isEmpty()) {
            String filename = saveFile(photo);
            product.setPhotoUrl("/img/" + filename);
        }
        productService.insert(product);
        ra.addFlashAttribute("msg", "商品添加成功！");
        return "redirect:/product/list";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        model.addAttribute("product", productService.findById(id));
        model.addAttribute("categories", categoryService.findAll());
        return "product/edit";
    }

    @PostMapping("/edit")
    public String edit(Product product,
                       @RequestParam(value = "photo", required = false) MultipartFile photo,
                       RedirectAttributes ra) {
        if (photo != null && !photo.isEmpty()) {
            String filename = saveFile(photo);
            product.setPhotoUrl("/img/" + filename);
        }
        productService.update(product);
        ra.addFlashAttribute("msg", "商品修改成功！");
        return "redirect:/product/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        productService.deleteById(id);
        ra.addFlashAttribute("msg", "商品删除成功！");
        return "redirect:/product/list";
    }

    /** 保存上传的图片到 upload 目录，返回生成的文件名 */
    private String saveFile(MultipartFile file) {
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString().substring(0, 8) + ext;
        try {
            file.transferTo(new File(dir, filename));
        } catch (IOException e) {
            throw new RuntimeException("图片上传失败", e);
        }
        return filename;
    }
}
