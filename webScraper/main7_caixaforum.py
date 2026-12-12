import requests
from bs4 import BeautifulSoup
import pandas as pd
import mysql.connector
import os 
from dotenv import load_dotenv
from datetime import datetime

load_dotenv()

url = "https://www.madridcitytourism.com/puntos-de-interes/caixaforum-madrid"

response = requests.get(url)
response.raise_for_status()
soup = BeautifulSoup(response.content, "html.parser")

columnas = ['nombre', 'sala_id', 'fecha_inicio', 'fecha_final', 'categoria', 'descripcion']
data = []
categoria = "expo" 
sala_id = 7

meses = {
    "enero": "01",
    "febrero": "02",
    "marzo": "03",
    "abril": "04",
    "mayo": "05",
    "junio": "06",
    "julio": "07",
    "agosto": "08",
    "septiembre": "09",
    "octubre": "10",
    "noviembre": "11",
    "diciembre": "12"
}

programacion = soup.find("section", class_="text-text-01")

if programacion:
    contenedor = programacion.select_one("div.flex.flex-col.gap-10.py-6")

    for exposicion in contenedor.find_all("div", recursive=False):
        nombre = exposicion.select_one("h3.typ-b-12")
        fecha = exposicion.select_one("div.flex.w-fit")
        descripcion = exposicion.select_one("div.rich-text")

        if nombre and fecha and descripcion:
            nombre_texto = nombre.get_text(strip=True)
            fecha_texto = fecha.get_text(strip=True)
            descripcion = descripcion.get_text(" ", strip=True)

            if fecha_texto.startswith("Hasta "):
                fecha_final = fecha_texto.removeprefix("Hasta ").strip()
                fecha_final = fecha_final.removeprefix("el ").strip()
                fecha_inicio = datetime.now().strftime("%Y-%m-%d")  # Fecha de inicio es la fecha actual si no pone nada

                # Convertir fecha_final a formato YYYY-MM-DD
                fecha_final = fecha_final.replace(" de ", " ")
                fecha_final = fecha_final.split(" ")
                if len(fecha_final) == 2:
                    dia = fecha_final[0].zfill(2)
                    mes = meses.get(fecha_final[1].lower(), "01")  # Obtener el número del mes, por defecto "01"
                    # Obtener el año actual
                    anio = datetime.now().strftime("%Y")
                    fecha_final = f"{anio}-{mes}-{dia}"

                    if mes < datetime.now().strftime("%m"):
                        anio = str(int(anio) + 1)  # Si el mes es menor que el actual, se asume que es del próximo año
                        fecha_final = f"{anio}-{mes}-{dia}"
                else:
                    dia = fecha_final[0].zfill(2)
                    mes = meses.get(fecha_final[1].lower(), "01")  # Obtener el número del mes, por defecto "01"
                    anio = fecha_final[2]  # Obtener el año de la fecha final
                    fecha_final = f"{anio}-{mes}-{dia}"

            if fecha_texto.startswith("Del "): # hay una fecha de inicio y una fecha final, por lo que hay que parsearlas
                fechas = fecha_texto.removeprefix("Del ").split(" al ")

                fecha_inicio_texto = fechas[0]
                fecha_final_texto = fechas[1]
                fecha_inicio = fecha_inicio_texto.replace(" de ", " ")

                dia_inicio = fecha_inicio.split(" ")[0]  # Obtener el día
                mes_inicio = meses.get(fecha_inicio.split(" ")[1].lower(), "01")  # Obtener el número del mes, por defecto "01"

                if len(fecha_inicio) == 3 and fecha_inicio[2].isdigit():
                    anio_inicio = int(fecha_inicio[2])
                    fecha_inicio = f"{anio_inicio}-{mes_inicio}-{int(dia_inicio):02d}"
                else:
                    fecha_final_dt = datetime.strptime(fecha_final, "%Y-%m-%d")

                    anio_inicio = fecha_final_dt.year

                    if (int(mes_inicio), int(dia_inicio)) > (fecha_final_dt.month, fecha_final_dt.day):
                        anio_inicio -= 1

                    fecha_inicio = f"{anio_inicio}-{mes_inicio}-{int(dia_inicio):02d}"

                fecha_final_texto = fecha_final_texto.replace(" al ", " ")
                partes_fecha_final = fecha_final_texto.replace(" de ", " ").split(" ")
                dia_final = partes_fecha_final[0]  # Obtener el día
                mes_final = meses.get(partes_fecha_final[1].lower(), "01")

                if len(partes_fecha_final) == 3 and partes_fecha_final[2].isdigit():
                    anio_final = int(partes_fecha_final[2])
                    fecha_final = f"{anio_final}-{mes_final}-{int(dia_final):02d}"
                else:
                    fecha_final_dt = datetime.strptime(fecha_final, "%Y-%m-%d")
                    anio_final = fecha_final_dt.year

        data.append([nombre_texto, sala_id, fecha_inicio, fecha_final, categoria, descripcion])
    print(data)

df = pd.DataFrame(data, columns=columnas)
df.to_csv("webScraper/datos/eventos7.csv", index=False, encoding="utf-8-sig")


conexion = mysql.connector.connect(
    host = os.getenv("DB_HOST"),
    user = os.getenv("DB_USER"),
    password = os.getenv("DB_PASSWORD"),
    database = os.getenv("DB_NAME")
)

cursor = conexion.cursor()

csv_file = 'webScraper/datos/eventos7.csv'

datos = pd.read_csv(csv_file)

for index, row in datos.iterrows():
    cursor.execute(
        "INSERT INTO eventos (nombre, sala_id, fecha_inicio, fecha_final, categoria, descripcion) VALUES (%s, %s, %s, %s, %s, %s)",
        (row['nombre'], row['sala_id'], row['fecha_inicio'], row['fecha_final'], row['categoria'], row['descripcion'])
    )

conexion.commit()
print("Todo ok")

cursor.close()
conexion.close()