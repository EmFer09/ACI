import requests
from bs4 import BeautifulSoup
import pandas as pd
import mysql.connector
import os 
from dotenv import load_dotenv
from datetime import datetime

load_dotenv()

url = "https://www.fundacionmapfre.org/arte-y-cultura/exposiciones/"


response = requests.get(url)
response.raise_for_status()
soup = BeautifulSoup(response.content, "html.parser")

columnas = ['nombre', 'sala_id', 'fecha_inicio', 'fecha_final', 'categoria']
data = []
categoria = "expo" 
sala_id = 8

meses = {
    ".ENE.": "01",
    ".FEB.": "02",
    ".MAR.": "03",
    ".ABR.": "04",
    ".MAY.": "05",
    ".JUN.": "06",
    ".JUL.": "07",
    ".AGO.": "08",
    ".SEP.": "09",
    ".OCT.": "10",
    ".NOV.": "11",
    ".DIC.": "12"
}

enlaces = soup.find_all("a", string="DESCUBRE LA EXPOSICIÓN")

for enlace in enlaces:
    if "/sala-recoletos/" in enlace.get("href", ""):

        fila = enlace.find_parent("div", class_="et_pb_row")

        titulo = fila.find("h2")
        nombre = titulo.get_text(strip=True) if titulo else None

        modulos = fila.find_all("div", class_="et_pb_text_inner") # todos los divs tienen la misma clase, por lo que se filtra por el contenido de texto para encontrar los que contienen las fechas

        fecha_inicio = None
        fecha_final = None

        for modulo in modulos:
            fecha = modulo.get_text(" ", strip=True)

            if any(mes in fecha for mes in meses):
                partes = fecha.split(".")
                
                dia_inicio = partes[0].strip()
                mes_inicio = partes[1].strip()
                anio_inicio = partes[2].strip()[0:4]  # Tomar solo los primeros 4 caracteres del año
              
                dia_final = partes[2].strip()[5:7]  # Tomar solo los últimos 2 caracteres del día
                mes_final = partes[3].strip()
                anio_final = partes[4].strip()

                mes_inicio_num = meses.get(f".{mes_inicio}.", "01")  # Obtener el número del mes, por defecto "01"
                mes_final_num = meses.get(f".{mes_final}.", "01")  # Obtener el número del mes, por defecto "01"

                fecha_inicio = f"{anio_inicio}-{mes_inicio_num}-{dia_inicio}"
                fecha_final = f"{anio_final}-{mes_final_num}-{dia_final}"

        if nombre and fecha_inicio and fecha_final:
            data.append([nombre, sala_id, fecha_inicio, fecha_final, categoria])

df = pd.DataFrame(data, columns=columnas)
df.to_csv("webScraper/datos/eventos8.csv", index=False, encoding="utf-8-sig")

conexion = mysql.connector.connect(
    host = os.getenv("DB_HOST"),
    user = os.getenv("DB_USER"),
    password = os.getenv("DB_PASSWORD"),
    database = os.getenv("DB_NAME")
)


cursor = conexion.cursor()

csv_file = 'webScraper/datos/eventos8.csv'

datos = pd.read_csv(csv_file, keep_default_na=False)

for index, row in datos.iterrows():
    cursor.execute(
        "INSERT INTO eventos (nombre, sala_id, fecha_inicio, fecha_final, categoria) VALUES (%s, %s, %s, %s, %s)",
        (row['nombre'], row['sala_id'], row['fecha_inicio'], row['fecha_final'], row['categoria'])
    )

conexion.commit()
print("Todo ok")

cursor.close()
conexion.close()
