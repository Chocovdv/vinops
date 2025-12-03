# Módulo ML de estimación de vendimia

Este directorio contiene los scripts y datos usados para entrenar
el modelo de **estimación de fecha de vendimia** a partir de los
muestreos de campo.

El flujo es:

1. Recoger datos de muestreos de viñedo (Brix, grado probable, fecha, etc.).
2. Guardarlos en un CSV en `ml/data/muestras_vendimia.csv`.
3. Entrenar un modelo de regresión lineal con Python + scikit-learn.
4. Copiar los coeficientes aprendidos al servicio Java `VendimiaMlService`.
5. La API REST usa esos coeficientes para estimar los días restantes
   hasta vendimia y la fecha recomendada.

---

## 1. Estructura de carpetas

- `ml/data/muestras_vendimia.csv`  
  Fichero con el histórico de muestreos y fechas reales de vendimia.

- `ml/train_vendimia_model.py`  
  Script de entrenamiento. Lee el CSV, prepara las variables y entrena
  una regresión lineal.

---

## 2. Entorno virtual (opcional pero recomendado)

Desde la carpeta `ml/`:

```bash
# Crear entorno virtual
python -m venv .venv

# Activar entorno (PowerShell)
.\.venv\Scripts\Activate.ps1

# Activar entorno (cmd clásico)
.\.venv\Scripts\activate.bat

# Instalar dependencias
pip install -r requirements.txt
