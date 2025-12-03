from pathlib import Path

import pandas as pd
from sklearn.linear_model import LinearRegression


def main():
    base_dir = Path(__file__).resolve().parent
    data_path = base_dir / "data" / "muestras_vendimia.csv"

    print(f"Usando datos de: {data_path}")

    # 1) Leer CSV
    df = pd.read_csv(
        data_path,
        parse_dates=["fecha_muestreo", "fecha_vendimia_real"],
    )

    # 2) Calcular variables derivadas
    df["dia_del_anyo"] = df["fecha_muestreo"].dt.dayofyear
    df["dias_hasta_vendimia"] = (
        df["fecha_vendimia_real"] - df["fecha_muestreo"]
    ).dt.days

    # Nos quedamos solo con filas donde la vendimia es posterior al muestreo
    df = df[df["dias_hasta_vendimia"] >= 0].copy()

    print("Número de muestras usadas para entrenar:", len(df))

    # 3) Variables de entrada X
    X = df[["valor_parametro", "grado_probable_muestreo", "dia_del_anyo"]].values

    # 4) Variable objetivo y
    y = df["dias_hasta_vendimia"].values

    # 5) Entrenar modelo lineal
    model = LinearRegression()
    model.fit(X, y)

    # 6) Mostrar coeficientes para pegarlos en Java
    print("\n=== Coeficientes del modelo ===")
    print(f"INTERCEPT         = {model.intercept_:.6f}")
    print(f"COEF_BRIX         = {model.coef_[0]:.6f}")
    print(f"COEF_GRADO        = {model.coef_[1]:.6f}")
    print(f"COEF_DIA_DEL_ANYO = {model.coef_[2]:.6f}")

    # 7) (Opcional) Ver un resumen de los datos
    print("\nEjemplo de primeras filas usadas:")
    print(
        df[
            [
                "parcela_id",
                "fecha_muestreo",
                "valor_parametro",
                "grado_probable_muestreo",
                "dia_del_anyo",
                "dias_hasta_vendimia",
            ]
        ].head()
    )


if __name__ == "__main__":
    main()
