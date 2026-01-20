FROM python:3.11-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY order.proto .
RUN python -m grpc_tools.protoc -I. --python_out=. --grpc_python_out=. order.proto

COPY order_service.py .

EXPOSE 50052

CMD ["python", "order_service.py"]