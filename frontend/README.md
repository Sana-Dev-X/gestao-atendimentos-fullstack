# Clara Gestão — Frontend

Interface Angular do projeto demonstrativo. Consulte o [README principal](../README.md) para arquitetura, backend e execução integrada.

```bash
npm ci
npm run dev
```

O proxy encaminha `/api` para `http://localhost:8080`.

## Verificações

```bash
npm run build
npm test
```

Defina `CHROME_BIN` caso Chrome, Edge ou Chromium não seja localizado automaticamente.
