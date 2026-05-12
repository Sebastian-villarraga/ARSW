# Lab 08 — Infraestructura como Código con Terraform (Azure)

## 👤 Información
- **Nombre:** Sebastián Villarraga
- **Curso:** ARSW / BluePrints
- **Fecha:** 2026

---

# 🎯 Objetivo

El objetivo de este laboratorio fue diseñar, desplegar y validar una arquitectura de alta disponibilidad en Azure utilizando Terraform como herramienta de Infraestructura como Código (IaC), aplicando buenas prácticas de modularización, seguridad y automatización.

---

# 🏗️ Arquitectura Implementada

La solución desplegada consiste en:

- **Resource Group:** Contenedor lógico de recursos
- **Virtual Network (VNet):** Red privada (`10.10.0.0/16`)
- **Subnet:** subnet-web
- **2 Máquinas Virtuales Linux (Ubuntu 22.04)**
- **Network Interfaces (NICs)**
- **Load Balancer (L4) público**
- **Public IP**
- **Network Security Group (NSG)**
- **Azure Storage (backend remoto para Terraform)**

---

# 🔁 Flujo de la Arquitectura

1. El usuario accede a la IP pública del Load Balancer.
2. El Load Balancer distribuye las solicitudes HTTP (puerto 80).
3. Las solicitudes son enviadas a una de las VMs disponibles.
4. Cada VM responde con su hostname mediante NGINX.

---

# ⚙️ Implementación con Terraform

## 🔹 Estructura del Proyecto

```hcl
infra/
├── main.tf
├── providers.tf
├── variables.tf
├── outputs.tf
├── backend.hcl
├── cloud-init.yaml
└── env/dev.tfvars

modules/
├── vnet/
├── compute/
└── lb/
```

![img.png](img.png)

![img_1.png](img_1.png)

## 🔹 Backend Remoto

Se configuró un backend remoto en Azure Storage para:

- Persistencia del estado
- Bloqueo de concurrencia (state locking)

```hcl
resource_group_name  = "rg-tfstate-lab8"
storage_account_name = "sttfstateXXXX"
container_name       = "tfstate"
key                  = "terraform.tfstate"
```

## 🔹 Módulos Implementados

### 📦 VNET
- Creación de red virtual
- Subnet para VMs

### 💻 COMPUTE
- Creación de múltiples VMs
- Configuración SSH con llave pública
- Uso de cloud-init para automatización

### 🌐 LOAD BALANCER
- IP pública
- Backend pool
- Health probe
- Regla de balanceo (80 → 80)
- Asociación de NICs
- NSG para seguridad

---

## Seguridad

Se implementaron las siguientes medidas:

- Acceso SSH restringido a una IP específica (/32)
- Tráfico HTTP abierto (puerto 80)
- Uso de llaves SSH (sin contraseñas)
- NSG aplicado a interfaces de red

---

## Despliegue

### 🔹 Comandos utilizados
```bash
terraform init -backend-config="backend.hcl"
terraform validate
terraform plan -var-file="env/dev.tfvars"
terraform apply -var-file="env/dev.tfvars"
```

## 🌐 Evidencia de Funcionamiento

**IP pública del Load Balancer:**

http://20.85.229.49

**Respuesta esperada:**

Hola desde lab8-vm-0  
Hola desde lab8-vm-1  

🔁 Al refrescar, el tráfico alterna entre ambas VMs, demostrando:

- Balanceo de carga correcto  
- Health probe funcionando  
- Alta disponibilidad  

---

## 💰 Costos Aproximados

- VM Standard_B1s (2 instancias)  
- Load Balancer Standard  
- Public IP  
- Storage Account  

Costo estimado bajo (cubierto por Azure for Students).

---

## 🧠 Reflexión Técnica

Durante el laboratorio se evidenció la importancia de:

- La modularización en Terraform para mantener código organizado y reutilizable.  
- El uso de backend remoto para evitar conflictos de estado.  
- La configuración correcta del Load Balancer, especialmente:  
  - Backend pool  
  - Health probe  
  - Asociación de NICs  
- La automatización con cloud-init, la cual puede fallar si no se maneja correctamente.  

Un reto importante fue el diagnóstico del balanceo, donde se identificó que una VM no estaba respondiendo al health probe debido a problemas en la inicialización de NGINX.

---

## ⚖️ Trade-offs

| Decisión            | Ventaja             | Desventaja                         |
|--------------------|--------------------|------------------------------------|
| Load Balancer L4   | Simplicidad        | Menor control (no HTTP avanzado)   |
| VM individuales    | Fácil configuración| No autoescalable                  |
| cloud-init         | Automatización     | Puede fallar silenciosamente       |

---

## 🔄 Mejoras Futuras

- Uso de VM Scale Set (autoescalado)  
- Implementar Application Gateway (L7)  
- Agregar monitoreo con Azure Monitor  
- Configurar alertas y métricas  
- Uso de Azure Bastion para mayor seguridad  

---

## 🧹 Limpieza

Para evitar costos:

```bash
terraform destroy -var-file="env/dev.tfvars"
```

## ✅ Conclusión

Se logró implementar exitosamente una arquitectura en Azure utilizando Terraform, cumpliendo con los requisitos de alta disponibilidad, seguridad básica y automatización. El laboratorio permitió comprender la importancia de IaC en entornos modernos y su aplicabilidad en escenarios reales.