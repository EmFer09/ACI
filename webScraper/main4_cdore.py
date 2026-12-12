import requests
from bs4 import BeautifulSoup
import pandas as pd
import mysql.connector
import os 
from dotenv import load_dotenv
from datetime import datetime

load_dotenv()

columnas = ['nombre', 'sala_id', 'fecha_inicio', 'categoria', 'descripcion', 'hora']
data = []
categoria = "película" 
sala_id = 4

# esta web pone las películas en distintas páginas por lo que hay que reccorrer todas las páginas para obtener todas 
for numero_pagina in range(1, 5):

    url = f"https://entradasfilmoteca.sacatuentrada.es/es/busqueda?pagina={numero_pagina}"

    response = requests.get(url)
    response.raise_for_status()

    soup = BeautifulSoup(response.content, "html.parser")

    # pongo un filtro a peliculas para que excluya la información de los bonos que tiene la misma clase de div y h2 pero no tienen fecha y hora
    peliculas = [
        p for p in soup.find_all("div", attrs={"data-fecha": True})
        if p.find("h2", class_="titulo")
        and "Fecha y Hora:" in p.find("div", class_="descripcion").get_text()
    ]

    for pelicula in peliculas:
        nombre = pelicula.find("h2", class_="titulo").get_text(strip=True)
        fecha_inicio = pelicula["data-fecha"]

        texto = pelicula.find("div", class_="descripcion").get_text(" ", strip=True)

        info_sesion = texto.split("(")[1].split(")")[0]
        descripcion = info_sesion.split(".", 1)[1].strip()

        hora = texto.split(" a las ")[1].split("h")[0]
        data.append([nombre, sala_id, fecha_inicio, categoria, descripcion, hora]) 
print(data)

df = pd.DataFrame(data, columns=columnas) 
df.to_csv("webScraper/datos/eventos4.csv", index=False, encoding="utf-8-sig")

conexion = mysql.connector.connect(
     host = os.getenv("DB_HOST"),
     user = os.getenv("DB_USER"),
     password = os.getenv("DB_PASSWORD"),
     database = os.getenv("DB_NAME")
)

cursor = conexion.cursor()

csv_file = 'webScraper/datos/eventos4.csv'

datos = pd.read_csv(csv_file)

for index, row in datos.iterrows():
    cursor.execute(
        "INSERT INTO eventos (nombre, sala_id, fecha_inicio, descripcion, hora, categoria) VALUES (%s, %s, %s, %s, %s, %s)",
        (row['nombre'], row['sala_id'], row['fecha_inicio'], row['descripcion'], row['hora'], row['categoria'])
    )

conexion.commit()
print("Todo ok")

cursor.close()
conexion.close() 
        