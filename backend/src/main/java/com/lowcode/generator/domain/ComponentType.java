package com.lowcode.generator.domain;

/**
 * 组件类型枚举：用户选择要创建什么，而不是让 AI 猜。
 * 每种类型定义默认风格、布局、是否只有前台、描述。
 */
public enum ComponentType {

    SHOPPING_CART("购物车", "front", "product", true,
            "商品加购、数量调整、结算入口", "需要名称、价格、数量、图片字段"),
    ORDER_LIST("订单列表", "front", "order", false,
            "订单展示、状态流转、操作入口", "需要订单号、状态、金额字段"),
    PRODUCT_DISPLAY("商品展示", "front", "product", false,
            "商品卡片列表、详情跳转、加购", "需要名称、价格、图片字段"),
    DATA_TABLE("数据管理", "admin", null, false,
            "增删改查、分页搜索、批量操作", "适合后台管理系统"),
    FORM_PAGE("表单页", "admin", null, false,
            "数据录入、字段校验、提交保存", "适合新建/编辑数据"),
    DASHBOARD("仪表盘", "admin", null, false,
            "数据统计、图表展示、概览卡片", "适合统计分析页面"),
    NAVIGATION("导航栏", "front", "nav", true,
            "顶部导航、菜单、面包屑", "通常不需要数据库表"),
    CUSTOM("自定义", "auto", null, false,
            "自由配置风格与布局", "由 AI 或手动选择");

    private final String label;
    private final String defaultStyle;
    private final String defaultLayout;
    private final boolean frontendOnly;
    private final String description;
    private final String hint;

    ComponentType(String label, String defaultStyle, String defaultLayout,
                  boolean frontendOnly, String description, String hint) {
        this.label = label;
        this.defaultStyle = defaultStyle;
        this.defaultLayout = defaultLayout;
        this.frontendOnly = frontendOnly;
        this.description = description;
        this.hint = hint;
    }

    public String getLabel() { return label; }
    public String getDefaultStyle() { return defaultStyle; }
    public String getDefaultLayout() { return defaultLayout; }
    public boolean isFrontendOnly() { return frontendOnly; }
    public String getDescription() { return description; }
    public String getHint() { return hint; }
}
