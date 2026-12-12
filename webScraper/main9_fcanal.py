import requests
from bs4 import BeautifulSoup
import pandas as pd
import mysql.connector
import os 
from dotenv import load_dotenv
from datetime import datetime

load_dotenv()

url = "https://www.fundacioncanal.com/exposiciones/"


response = requests.get(url)
response.raise_for_status()
soup = BeautifulSoup(response.content, "html.parser")

columnas = ['nombre', 'sala_id', 'fecha_inicio', 'fecha_final', 'categoria', 'descripcion']
data = []
categoria = "expo" 
sala_id = 9

exposiciones = soup.find_all("div", class_="exposiciones_contenido")

for exposicion in exposiciones:
    fecha = exposicion.select_one("div.fecha")
    nombre_texto = exposicion.select_one("h2.categoria_titulo")
    descripcion_texto = exposicion.select_one("div.texto_1.fuentes")
    descripcion_link = exposicion.select_one("a.exposiciones_mas.boton_1")
    
    texto = descripcion_texto.get_text(" ", strip=True) if descripcion_texto else ""

    link = descripcion_link.get("href") if descripcion_link else ""

    descripcion = f"{texto} {link}".strip() or None

    if fecha and nombre_texto and descripcion:
        nombre = nombre_texto.get_text(strip=True)
        fecha_texto = fecha.get_text(strip=True)

        fecha_texto = fecha.get_text(" ", strip=True).strip()

        fecha_texto = fecha_texto.rstrip(" -")

        partes = fecha_texto.split(" - ")

        fecha_inicio = partes[0].strip()
        fecha_final = partes[1].strip() if len(partes) > 1 else None

        fecha_inicio = datetime.strptime(fecha_inicio, "%d/%m/%Y").strftime("%Y-%m-%d")

        if fecha_final:
            fecha_final = datetime.strptime(fecha_final, "%d/%m/%Y").strftime("%Y-%m-%d")

        data.append([nombre, sala_id, fecha_inicio, fecha_final, categoria, descripcion]) 
    
print(data)

df = pd.DataFrame(data, columns=columnas)
df.to_csv("webScraper/datos/eventos9.csv", index=False, encoding="utf-8-sig")

conexion = mysql.connector.connect(
    host = os.getenv("DB_HOST"),
    user = os.getenv("DB_USER"),
    password = os.getenv("DB_PASSWORD"),
    database = os.getenv("DB_NAME")
)

cursor = conexion.cursor()

csv_file = 'webScraper/datos/eventos9.csv'

datos = pd.read_csv(csv_file, keep_default_na=False)

for index, row in datos.iterrows():
    fecha_final = row['fecha_final'] if row['fecha_final'] != '' else None
    cursor.execute(
        "INSERT INTO eventos (nombre, sala_id, fecha_inicio, fecha_final, categoria, descripcion) VALUES (%s, %s, %s, %s, %s, %s)",
        (row['nombre'], row['sala_id'], row['fecha_inicio'], fecha_final, row['categoria'], row['descripcion'])
)
    

conexion.commit()
print("Todo ok")

cursor.close()
conexion.close()
