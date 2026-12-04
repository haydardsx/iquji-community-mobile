// Skiko 在浏览器中从预览页解析相邻资源，避免 Webpack 将构建目录写入模块 URL。
config.plugins.push(new (require("webpack").DefinePlugin)({
  "import.meta.url": "document.baseURI",
}));
