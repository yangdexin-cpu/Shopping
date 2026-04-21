package com.mall.demo.service;

import com.mall.demo.model.Category;
import com.mall.demo.model.Product;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class MockCatalogRepository {

    private final List<Category> categories;
    private final Map<String, Product> productsById;

    public MockCatalogRepository() {
        this.categories = List.of(
                new Category("cat-phone", "手机数码", "📱", "#4f6bed"),
                new Category("cat-pc", "电脑办公", "💻", "#2bb673"),
                new Category("cat-audio", "影音娱乐", "🎧", "#e07a5f"),
                new Category("cat-home", "智能家居", "🏠", "#9b5de5"),
                new Category("cat-wear", "穿戴出行", "⌚", "#00bbf9"),
                new Category("cat-life", "生活好物", "☕", "#f15bb5")
        );

        List<Product> all = new ArrayList<>();
        all.addAll(phones());
        all.addAll(pcs());
        all.addAll(audio());
        all.addAll(home());
        all.addAll(wear());
        all.addAll(life());

        this.productsById = all.stream()
                .collect(Collectors.toConcurrentMap(Product::id, p -> p));
    }

    public List<Category> categories() {
        return categories;
    }

    public Optional<Product> product(String id) {
        return Optional.ofNullable(productsById.get(id));
    }

    public List<Product> productsByCategory(String categoryId) {
        return productsById.values().stream()
                .filter(p -> p.categoryId().equals(categoryId))
                .sorted(Comparator.comparing(Product::monthlySales).reversed())
                .toList();
    }

    public List<Product> search(String keyword, String categoryId, Integer minPrice, Integer maxPrice,
                                 List<String> tags, String sortBy, String sortOrder) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        var stream = productsById.values().stream()
                .filter(p -> categoryId == null || categoryId.isBlank() || p.categoryId().equals(categoryId))
                .filter(p -> minPrice == null || p.priceCents() >= minPrice)
                .filter(p -> maxPrice == null || p.priceCents() <= maxPrice)
                .filter(p -> tags == null || tags.isEmpty() || p.tags().stream().anyMatch(t -> tags.contains(t)))
                .filter(p -> k.isEmpty()
                        || p.name().toLowerCase(Locale.ROOT).contains(k)
                        || p.summary().toLowerCase(Locale.ROOT).contains(k)
                        || p.tags().stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).contains(k)));

        Comparator<Product> comparator = switch (sortBy == null ? "" : sortBy.toLowerCase()) {
            case "price" -> Comparator.comparing(Product::priceCents);
            case "sales" -> Comparator.comparing(Product::monthlySales);
            case "rating" -> Comparator.comparing(Product::rating);
            default -> Comparator.comparing(Product::monthlySales);
        };

        if ("asc".equalsIgnoreCase(sortOrder)) {
            stream = stream.sorted(comparator);
        } else {
            stream = stream.sorted(comparator.reversed());
        }

        return stream.toList();
    }

    public List<Product> getRecommendations(String excludeProductId, String categoryId, int limit) {
        return productsById.values().stream()
                .filter(p -> !p.id().equals(excludeProductId))
                .filter(p -> categoryId == null || p.categoryId().equals(categoryId))
                .sorted(Comparator.comparing(Product::monthlySales).reversed())
                .limit(limit)
                .toList();
    }

    public List<String> getAllTags() {
        return productsById.values().stream()
                .flatMap(p -> p.tags().stream())
                .distinct()
                .sorted()
                .toList();
    }

    public List<Product> getHotProducts(int limit) {
        return productsById.values().stream()
                .sorted(Comparator.comparing(Product::monthlySales).reversed())
                .limit(limit)
                .toList();
    }

    public List<Product> featured() {
        return productsById.values().stream()
                .sorted(Comparator.comparing(Product::monthlySales).reversed())
                .limit(8)
                .toList();
    }

    private static List<Product> phones() {
        String d = "<p>本商品为<strong>仿商城演示数据</strong>，无真实库存与发货。</p><ul><li>高刷屏 · 长续航 · 多配色</li><li>支持门店自提（演示）</li></ul>";
        return List.of(
                p("p-nova-12", "星环 Nova 12", "cat-phone", 269900, 299900,
                        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&q=80",
                        List.of("5G", "影像", "轻薄"), "均衡旗舰，夜景更清晰", d, 4.8, 128903, 23112, 120),
                p("p-fold-air", "轻折 Air", "cat-phone", 799900, null,
                        "https://images.unsplash.com/photo-1592899677977-9c10ca588bbd?w=800&q=80",
                        List.of("折叠", "大屏"), "展开即是平板级视野", d, 4.6, 45210, 3012, 40),
                p("p-se-lite", "青春 SE", "cat-phone", 129900, 149900,
                        "https://images.unsplash.com/photo-1565843708713-671e00bde599?w=800&q=80",
                        List.of("入门", "长续航"), "日常社交与影音足够用", d, 4.5, 98234, 56002, 300),
                p("p-ultra-zoom", "远摄 Ultra", "cat-phone", 599900, 649900,
                        "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=800&q=80",
                        List.of("潜望", "专业"), "演唱会座位再远也能拍清", d, 4.9, 21009, 8801, 55)
        );
    }

    private static List<Product> pcs() {
        String d = "<p>办公学习两用，演示站点不提供保修与发票。</p>";
        return List.of(
                p("c-air-14", "轻刃 Air 14", "cat-pc", 459900, 499900,
                        "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=800&q=80",
                        List.of("轻薄", "高色域"), "1.2kg 金属机身，全天办公", d, 4.7, 33021, 12011, 88),
                p("c-pro-16", "创作 Pro 16", "cat-pc", 999900, null,
                        "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&q=80",
                        List.of("独显", "渲染"), "视频剪辑与三维更顺手", d, 4.8, 12033, 4021, 22),
                p("c-mini-nuc", "迷你主机 NUC", "cat-pc", 329900, 359900,
                        "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04?w=800&q=80",
                        List.of("小体积", "安静"), "桌面整洁，接口齐全", d, 4.4, 8120, 3300, 60)
        );
    }

    private static List<Product> audio() {
        String d = "<p>听感因人而异，以下为虚构参数说明。</p>";
        return List.of(
                p("a-buds-pro", "静域 Buds Pro", "cat-audio", 89900, 99900,
                        "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=800&q=80",
                        List.of("降噪", "通透"), "通勤地铁也能安静听歌", d, 4.6, 55210, 21000, 500),
                p("a-soundbar", "全景声回音壁", "cat-audio", 199900, 229900,
                        "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=800&q=80",
                        List.of("家庭影院", "HDMI eARC"), "客厅观影氛围感拉满", d, 4.5, 3201, 812, 35),
                p("a-dac", "便携解码耳放", "cat-audio", 45900, null,
                        "https://images.unsplash.com/photo-1484704849700-f985a056bd40?w=800&q=80",
                        List.of("Hi-Fi", "小尾巴"), "手机也能推好大耳", d, 4.3, 2102, 6000, 200)
        );
    }

    private static List<Product> home() {
        String d = "<p>智能联动为演示逻辑，不接真实设备。</p>";
        return List.of(
                p("h-light-rgb", "节律灯带", "cat-home", 19900, 24900,
                        "https://images.unsplash.com/photo-1565814329452-e1efa1c317aa?w=800&q=80",
                        List.of("RGB", "米家风格"), "支持场景联动与定时", d, 4.4, 12033, 15000, 400),
                p("h-vac", "扫拖一体机 X", "cat-home", 249900, 279900,
                        "https://images.unsplash.com/photo-1558317374-067fb5f30001?w=800&q=80",
                        List.of("激光导航", "自清洁"), "地毯识别，禁区虚拟墙", d, 4.7, 8821, 5200, 70),
                p("h-air", "空气净化器 4", "cat-home", 129900, null,
                        "https://images.unsplash.com/photo-1585771724684-38269d6639fd?w=800&q=80",
                        List.of("静音", "数显"), "卧室整夜低噪运行", d, 4.5, 19002, 9000, 120)
        );
    }

    private static List<Product> wear() {
        String d = "<p>健康数据为随机演示字段。</p>";
        return List.of(
                w("w-watch-gt", "探索者 GT", "cat-wear", 119900, 139900,
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&q=80",
                        List.of("血氧", "轨迹"), "两周典型续航", d, 4.6, 33021, 11000, 150),
                w("w-band-9", "活力手环 9", "cat-wear", 24900, 29900,
                        "https://images.unsplash.com/photo-1434493789847-2f02dc6ca35d?w=800&q=80",
                        List.of("睡眠", "支付"), "轻到无感佩戴", d, 4.4, 90120, 40000, 800),
                w("w-glasses", "音频眼镜", "cat-wear", 89900, null,
                        "https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=800&q=80",
                        List.of("开放声场", "防蓝光"), "听歌不堵耳", d, 4.2, 2100, 800, 45)
        );
    }

    private static List<Product> life() {
        String d = "<p>生活百货，图片为 Unsplash 占位。</p>";
        return List.of(
                p("l-kettle", "恒温电水壶", "cat-life", 9900, 12900,
                        "https://images.unsplash.com/photo-1570464197285-994b2f2a5855?w=800&q=80",
                        List.of("多段保温", "除氯沸腾"), "晨起一杯温水", d, 4.5, 21033, 18000, 600),
                p("l-mug", "智能随行杯", "cat-life", 15900, null,
                        "https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?w=800&q=80",
                        List.of("显示水温", "磁吸充电"), "泡茶不烫嘴", d, 4.3, 5201, 7000, 300),
                p("l-bag", "城市通勤双肩包", "cat-life", 29900, 35900,
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=800&q=80",
                        List.of("防水", "电脑仓"), "15.6 寸笔记本友好", d, 4.6, 8120, 5000, 200)
        );
    }

    private static Product p(String id, String name, String cat, int price, Integer orig, String img,
                             List<String> tags, String sum, String detail, double rating, int reviews, int sales, int stock) {
        return new Product(id, name, cat, price, orig, img, tags, sum, detail, rating, reviews, sales, stock);
    }

    private static Product w(String id, String name, String cat, int price, Integer orig, String img,
                             List<String> tags, String sum, String detail, double rating, int reviews, int sales, int stock) {
        return p(id, name, cat, price, orig, img, tags, sum, detail, rating, reviews, sales, stock);
    }
}
