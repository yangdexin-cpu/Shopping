package com.mall.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    @GetMapping("/banners")
    public List<Map<String, Object>> banners() {
        return List.of(
                Map.of(
                        "id", "b1",
                        "title", "春季焕新周",
                        "subtitle", "手机数码至高立减 ¥800（演示）",
                        "image", "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=1600&q=80",
                        "linkCategoryId", "cat-phone",
                        "tone", "dark"
                ),
                Map.of(
                        "id", "b2",
                        "title", "桌面生产力套装",
                        "subtitle", "轻薄本 + 显示器组合推荐",
                        "image", "https://images.unsplash.com/photo-1527443224154-c4a3942d3aaf?w=1600&q=80",
                        "linkCategoryId", "cat-pc",
                        "tone", "light"
                ),
                Map.of(
                        "id", "b3",
                        "title", "把影院搬回家",
                        "subtitle", "回音壁 / 投影周边好物",
                        "image", "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=1600&q=80",
                        "linkCategoryId", "cat-audio",
                        "tone", "dark"
                )
        );
    }

    @GetMapping("/tiles")
    public List<Map<String, Object>> tiles() {
        return List.of(
                Map.of("id", "t1", "label", "领券中心", "icon", "Ticket", "hint", "MALL-88", "to", "/promo"),
                Map.of("id", "t2", "label", "新品日历", "icon", "Calendar", "hint", "周二上新", "to", "/category/cat-phone"),
                Map.of("id", "t3", "label", "以旧换新", "icon", "Refresh", "hint", "估价演示", "to", "/help"),
                Map.of("id", "t4", "label", "企业采购", "icon", "OfficeBuilding", "hint", "对公开票", "to", "/help")
        );
    }
}
