FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY user.proto .
RUN python -m grpc_tools.protoc -I. --python_out=. --grpc_python_out=. user.proto
COPY order.proto .
RUN python -m grpc_tools.protoc -I. --python_out=. --grpc_python_out=. order.proto

COPY gateway.py .

EXPOSE 8000

CMD ["python", "gateway.py"]