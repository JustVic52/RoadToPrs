Repositorio de la herramienta de cálculo del Road To Prs (RTP). Extrae automáticamente los datos de un WCIF de una competición con RTP y compara los resultados con el formulario. Devuelve una lista rankeada de todos los participantes y sus puntaciones.

Comando para generar el fichero txt con el ranking: 

"""
curl -X POST "http://localhost:8080/api/predictor/process" \
           -F "competitionId=CanetdenBerenguerOpen2026" \
           -F "file=@./Descargas/pruebaRoad.csv"
"""

Repositorio creado por Víctor Martín Sola. Pendiente de integración con la AES
