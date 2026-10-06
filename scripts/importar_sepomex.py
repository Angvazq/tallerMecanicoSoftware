#!/usr/bin/env python3
"""Importa el TXT SEPOMEX latin1 a MySQL en lotes idempotentes de 1,000 filas."""
import csv
import os
import subprocess
import sys

ARCHIVO = sys.argv[1] if len(sys.argv) > 1 else "CPdescargatxt/CPdescarga.txt"
CONEXION = ["mariadb", "-h", "127.0.0.1", "-P", "3307", "-u", "angel", f"-p{os.getenv('DB_PASSWORD', 'angel123')}", "taller_norte"]


def ejecutar(sql):
    """Ejecuta SQL UTF-8 en MariaDB y detiene la importación ante un error."""
    subprocess.run(CONEXION, input=sql, text=True, encoding="utf-8", check=True)


def escapar(valor):
    """Escapa valores para las literales SQL generadas desde el catálogo confiable."""
    return valor.replace("\\", "\\\\").replace("'", "\\'")


def insertar_lote(lote):
    """Inserta hasta 1,000 filas usando INSERT IGNORE para evitar duplicados al reejecutar."""
    valores = ",".join("('%s','%s','%s','%s','%s')" % tuple(escapar(x) for x in fila) for fila in lote)
    ejecutar("INSERT IGNORE INTO codigos_postales(cp,colonia,tipo_asentamiento,municipio,estado) VALUES " + valores + ";")


def main():
    """Valida TXT, columnas SEPOMEX, inserta lotes y reporta el total final."""
    if not os.path.isfile(ARCHIVO) or os.path.getsize(ARCHIVO) < 1_000_000:
        raise SystemExit("Archivo SEPOMEX inválido: tamaño insuficiente.")
    ejecutar("CREATE TABLE IF NOT EXISTS codigos_postales (cp CHAR(5) NOT NULL, colonia VARCHAR(150) NOT NULL, tipo_asentamiento VARCHAR(100) NOT NULL, municipio VARCHAR(150) NOT NULL, estado VARCHAR(150) NOT NULL, PRIMARY KEY(cp,colonia,municipio,estado), INDEX idx_codigos_postales_cp(cp));")
    procesadas, lote = 0, []
    with open(ARCHIVO, encoding="latin1", newline="") as archivo:
        next(archivo)  # Aviso legal de SEPOMEX.
        encabezado = next(archivo).strip().split("|")
        esperado = ["d_codigo", "d_asenta", "d_tipo_asenta", "D_mnpio", "d_estado"]
        if encabezado[:5] != esperado:
            raise SystemExit("Columnas SEPOMEX no esperadas: " + str(encabezado[:5]))
        for fila in csv.reader(archivo, delimiter="|"):
            if len(fila) < 5:
                continue
            lote.append(tuple(celda.strip() for celda in fila[:5]))
            if len(lote) == 1000:
                insertar_lote(lote)
                procesadas += len(lote)
                lote = []
    if lote:
        insertar_lote(lote)
        procesadas += len(lote)
    resultado = subprocess.run(CONEXION + ["-N", "-e", "SELECT COUNT(*) FROM codigos_postales"], capture_output=True, text=True, encoding="utf-8", check=True)
    print(f"Filas procesadas: {procesadas}; total catálogo: {resultado.stdout.strip()}")


if __name__ == "__main__":
    main()
