# Interface Angular

- `npm install` puis `npm start` : interface sur http://localhost:4200
- `npm test` : tests, `npm run build` : version de production

L'interface appelle uniquement la Gateway (port 9999), avec les chemins `/collecte/**` et `/analyse/**`.
En developpement, `proxy.conf.json` transmet ces chemins a la Gateway : aucun reglage CORS n'est necessaire.
