# Prompts usados con IA — Segundo Parcial

**Autora:** Adriana Milenka Torrico Cardoso

---

## Prompt 0

> Conecta este proyecto (2doParc) con mi repositorio vacío https://github.com/Nox4dr1/2doParcial-PrograIII.git
> 1. git init con la rama main y agrega el remoto origin.
> 2. Revisa que el .gitignore excluya local.properties, /build, /app/build, .gradle y los archivos locales de .idea.
> 3. Crea la carpeta docs/ y el archivo docs/prompts.md con el título "Prompts usados con IA — Segundo Parcial"
>    y mi nombre: Adriana Milenka Torrico Cardoso. Copia en él este prompt como "Prompt 0" con un resumen de lo que hiciste.
> 4. Haz el commit "chore: crea el proyecto base y lo conecta con GitHub" y súbelo con git push -u origin main.
> Mis commits deben salir con mi nombre; si git pide identidad, avísame antes de configurarla.

**Resumen de lo realizado:**

- Se inicializó el repositorio Git con la rama `main` (`git init -b main`) y se agregó el remoto `origin`
  apuntando a `https://github.com/Nox4dr1/2doParcial-PrograIII.git`.
- Se revisó el `.gitignore` raíz: ya excluía `local.properties`, `/build`, `.gradle` y parte de `.idea`.
  Se añadió `/app/build` de forma explícita (además del `app/.gitignore` existente) y más archivos locales
  de `.idea` (`deploymentTargetSelector.xml`, `other.xml`, `studiobot.xml`, `shelf`, etc.), junto con `.kotlin`.
- Se verificó que la identidad de Git ya estaba configurada globalmente con el nombre
  "Adriana Milenka Torrico Cardoso", por lo que no fue necesario configurarla.
- Se creó `docs/prompts.md` con este registro.
- Se hizo el commit `chore: crea el proyecto base y lo conecta con GitHub` y se subió con `git push -u origin main`.
