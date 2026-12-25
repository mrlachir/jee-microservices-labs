- **Ouvrir le terminal PowerShell et lancer Maven.**

  ```powershell
  mvn -f POV-JAVA/pom.xml clean install
  ```

- **Construire et lancer le conteneur.**

  ```powershell
  docker build -t lab-2-30-pos:local POV-JAVA
  powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\deploy.ps1
  ```
---
1. 
![img.png](img.png)

2.
![img_1.png](img_1.png)
---
3.
![img_2.png](img_2.png)
---
4.
![img_3.png](img_3.png)
![img_4.png](img_4.png)
---
5.
![img_5.png](img_5.png)
