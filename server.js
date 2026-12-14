import express from 'express';
import fs from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const app = express();
const PORT = 3000;
const HOST = '0.0.0.0';

app.use(express.static(path.join(__dirname, 'public')));

app.get('/api/repo-files', async (_req, res) => {
  try {
    const [readme, license] = await Promise.all([
      fs.readFile(path.join(__dirname, 'README.md'), 'utf-8').catch(() => ''),
      fs.readFile(path.join(__dirname, 'LICENSE'), 'utf-8').catch(() => ''),
    ]);
    res.json({ readme, license });
  } catch {
    res.status(500).json({ error: 'Failed to read repository files' });
  }
});

app.get('/{*splat}', (_req, res) => {
  res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, HOST, () => {
  console.log(`Server listening on http://${HOST}:${PORT}`);
});
