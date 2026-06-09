Codigo de prueba de javascript
const express = require('express');
const fs = require('fs');
const { exec } = require('child_process');
const sqlite3 = require('sqlite3').verbose();

const app = express();
app.use(express.json());

// ❌ Vulnerabilidad: SQL Injection
app.post('/login', (req, res) => {
  const { user, password } = req.body;
  const db = new sqlite3.Database('users.db');
  const query = `SELECT * FROM users WHERE username='${user}' AND password='${password}'`;
  db.all(query, [], (err, rows) => {
    if (rows.length > 0) {
      res.send("Login exitoso");
    } else {
      res.send("Credenciales inválidas");
    }
  });
});

// ❌ Vulnerabilidad: Path Traversal
app.get('/read', (req, res) => {
  const filename = req.query.file;
  fs.readFile(filename, 'utf8', (err, data) => {
    if (err) return res.status(500).send("Error leyendo archivo");
    res.send(data);
  });
});

// ❌ Vulnerabilidad: Command Injection
app.post('/run', (req, res) => {
  const cmd = req.body.command;
  exec(cmd, (err, stdout, stderr) => {
    if (err) return res.status(500).send("Error ejecutando comando");
    res.send(stdout);
  });
});

app.listen(3000, () => {
  console.log("Servidor inseguro corriendo en http://localhost:3000");
});


