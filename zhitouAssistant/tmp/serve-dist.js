const http = require('http')
const fs = require('fs')
const path = require('path')
const root = path.join(__dirname, '..', 'dist')
const mime = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png', '.jpg': 'image/jpeg', '.svg': 'image/svg+xml', '.woff': 'font/woff', '.woff2': 'font/woff2', '.ttf': 'font/ttf', '.json': 'application/json', '.gif': 'image/gif', '.ico': 'image/x-icon' }
http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0].split('#')[0])
    let file = path.join(root, p)
    if (!fs.existsSync(file) || fs.statSync(file).isDirectory()) file = path.join(root, 'index.html')
    fs.readFile(file, (err, data) => {
        if (err) { res.writeHead(404); res.end('404'); return }
        res.writeHead(200, { 'Content-Type': mime[path.extname(file)] || 'application/octet-stream' })
        res.end(data)
    })
}).listen(8931, () => console.log('serving dist on http://localhost:8931'))
