const { createProxyMiddleware } = require("http-proxy-middleware");

const backend = "http://127.0.0.1:8083";

module.exports = function setupProxy(app) {
    app.use("/graphql", (req, res, next) => {
        const { host, origin } = req.headers;
        const hoteLocal = /^(localhost|127\.0\.0\.1)(:\d+)?$/i.test(host ?? "");

        if (!hoteLocal || (origin && origin !== `http://${host}`)) {
            return res.sendStatus(403);
        }

        next();
    });

    app.use(createProxyMiddleware("/graphql", {
        target: backend,
        changeOrigin: true,
        onProxyReq(proxyReq, req) {
            if (req.headers.origin) {
                proxyReq.setHeader("Origin", backend);
            }
        },
    }));
};
