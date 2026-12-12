from traceback import print_list

import requests
from bs4 import BeautifulSoup
import pandas as pd
import mysql.connector
import os 
from dotenv import load_dotenv
from datetime import datetime

load_dotenv()

url = "https://www.lacasaencendida.es/actividades?t%5B0%5D=activity_1"

headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/58.0.3029.110 Safari/537.3"
}


response = requests.get(url, headers=headers)
if response.status_code == 200:
    soup = BeautifulSoup(response.content, "html.parser")
else:
    print(f"Error al acceder a la página: {response.status_code}")

columnas = ['nombre', 'sala_id', 'fecha_inicio', 'fecha_final', 'categoria']
data = []
categoria = "expo" 
sala_id = 10

meses = {
    "ene": "01",
    "feb": "02",
    "mar": "03",
    "abr": "04",
    "may": "05",
    "jun": "06",
    "jul": "07",
    "ago": "08",
    "sep": "09",
    "oct": "10",
    "nov": "11",
    "dic": "12"
}
"""
exposiciones = soup.select("span.results-list__type")

print(len(exposiciones))
print(exposiciones[0].parent.parent.prettify())

"""
exposiciones = soup.find_all("article", class_="results-list__item")

for exposicion in exposiciones:
    nombre_texto = exposicion.select_one("h2.results-list__title")
    fecha = exposicion.select_one("span.results-list__date")

    nombre = nombre_texto.get_text(strip=True)
    
    if nombre:
        fecha_texto = fecha.get_text(strip=True)
        fecha_texto = fecha.get_text(" ", strip=True).strip()
        fecha_texto = fecha_texto.rstrip(" -")
        partes = fecha_texto.split(" - ")

        fecha_i = partes[0].strip()
        fecha_f = partes[1].strip() if len(partes) > 1 else None

        dia_inicio, mes_inicio, anio_inicio = fecha_i.split()
        dia_final, mes_final, anio_final = fecha_f.split()

        mes_inicio = meses[mes_inicio]
        mes_final = meses[mes_final]

        fecha_inicio = f"20{anio_inicio}-{mes_inicio}-{dia_inicio}"
        fecha_final = f"20{anio_final}-{mes_final}-{dia_final}"

    data.append([nombre, sala_id, fecha_inicio, fecha_final, categoria]) 
print(data)

df = pd.DataFrame(data, columns=columnas)
df.to_csv("webScraper/datos/eventos10.csv", index=False, encoding="utf-8-sig")

conexion = mysql.connector.connect(
    host = os.getenv("DB_HOST"),
    user = os.getenv("DB_USER"),
    password = os.getenv("DB_PASSWORD"),
    database = os.getenv("DB_NAME")
)

cursor = conexion.cursor()

csv_file = 'webScraper/datos/eventos10.csv'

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

   