import requests
from bs4 import BeautifulSoup
import pandas as pd
import mysql.connector
import os 
from dotenv import load_dotenv
from datetime import datetime

load_dotenv()

url = "https://www.comunidad.madrid/centros/sala-alcala-31"

response = requests.get(url)
response.raise_for_status()
soup = BeautifulSoup(response.content, "html.parser")

columnas = ['nombre', 'sala_id', 'fecha_inicio', 'fecha_final', 'categoria']
data = []
categoria = "expo" 
sala_id = 11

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

exposiciones = soup.find_all("div", class_="component-card-item")

for exposicion in exposiciones:
    nombre_texto = exposicion.select_one(".card-title h3")
    nombre = nombre_texto.get_text(" ", strip=True) if nombre_texto else None

    if nombre and nombre.startswith("Exposición"):
        fechas_texto = exposicion.select_one(".programming-information--date .field--content")

        if fechas_texto:
            fecha_entera = fechas_texto.get_text(" ", strip=True)
            partes_fecha = fecha_entera.split(".")

            fecha = partes_fecha[0].strip()

            fechas = fecha.removeprefix("Del ").split(" al ")
            
            fecha_inicio_texto = fechas[0]
            fecha_final_texto = fechas[1]
            fecha_i = fecha_inicio_texto.replace(" de ", " ")
            fecha_f = fecha_final_texto.replace(" de ", " ")

            dia_inicio, mes_inicio, anio_inicio = fecha_i.split()
            dia_final, mes_final, anio_final = fecha_f.split()

            mes_inicio = meses[mes_inicio]
            mes_final = meses[mes_final]

            fecha_inicio = f"{anio_inicio}-{mes_inicio}-{int(dia_inicio):02d}"
            fecha_final = f"{anio_final}-{mes_final}-{int(dia_final):02d}"


            data.append([nombre, sala_id, fecha_inicio, fecha_final, categoria]) 
print(data)

df = pd.DataFrame(data, columns=columnas)
df.to_csv("webScraper/datos/eventos11.csv", index=False, encoding="utf-8-sig")

conexion = mysql.connector.connect(
    host = os.getenv("DB_HOST"),
    user = os.getenv("DB_USER"),
    password = os.getenv("DB_PASSWORD"),
    database = os.getenv("DB_NAME")
)

cursor = conexion.cursor()

csv_file = 'webScraper/datos/eventos11.csv'

datos = pd.read_csv(csv_file, keep_default_na=False)

for index, row in datos.iterrows():
    fecha_final = row['fecha_final'] if row['fecha_final'] != '' else None
    cursor.execute(
        "INSERT INTO eventos (nombre, sala_id, fecha_inicio, fecha_final, categoria) VALUES (%s, %s, %s, %s, %s)",
        (row['nombre'], row['sala_id'], row['fecha_inicio'], fecha_final, row['categoria'])
)
    

conexion.commit()
print("Todo ok")

cursor.close()
conexion.close()