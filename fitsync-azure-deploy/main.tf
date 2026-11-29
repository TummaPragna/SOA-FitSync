
locals {
  common_tags = {
    Environment = "Development"
    Project     = "FitSync"
    ManagedBy   = "Terraform"
  }
}

resource "azurerm_resource_group" "fitsync" {
  name     = "rg-fitsync-cloud"
  location = var.location
  tags     = local.common_tags
}

resource "azurerm_virtual_network" "fitsync" {
  name                = "vnet-fitsync"
  address_space       = ["10.10.0.0/16"]
  location            = azurerm_resource_group.fitsync.location
  resource_group_name = azurerm_resource_group.fitsync.name
  tags                = local.common_tags
}

resource "azurerm_subnet" "fitsync" {
  name                 = "subnet-fitsync"
  resource_group_name  = azurerm_resource_group.fitsync.name
  virtual_network_name = azurerm_virtual_network.fitsync.name
  address_prefixes     = ["10.10.1.0/24"]
}

resource "azurerm_network_security_group" "fitsync" {
  name                = "nsg-fitsync"
  location            = azurerm_resource_group.fitsync.location
  resource_group_name = azurerm_resource_group.fitsync.name
  tags                = local.common_tags

  security_rule {
    name                       = "Allow-SSH-My-IP"
    priority                   = 100
    direction                  = "Inbound"
    access                     = "Allow"
    protocol                   = "Tcp"
    source_port_range          = "*"
    destination_port_range     = "22"
    source_address_prefix      = var.admin_ip
    destination_address_prefix = "*"
  }

  security_rule {
    name                       = "Allow-FitSync-Gateway"
    priority                   = 110
    direction                  = "Inbound"
    access                     = "Allow"
    protocol                   = "Tcp"
    source_port_range          = "*"
    destination_port_range     = "8080"
    source_address_prefix      = "*"
    destination_address_prefix = "*"
  }
}

resource "azurerm_public_ip" "fitsync" {
  name                = "pip-fitsync"
  location            = azurerm_resource_group.fitsync.location
  resource_group_name = azurerm_resource_group.fitsync.name
  allocation_method   = "Static"
  sku                 = "Standard"
  tags                = local.common_tags
}

resource "azurerm_network_interface" "fitsync" {
  name                = "nic-fitsync"
  location            = azurerm_resource_group.fitsync.location
  resource_group_name = azurerm_resource_group.fitsync.name
  tags                = local.common_tags

  ip_configuration {
    name                          = "internal"
    subnet_id                     = azurerm_subnet.fitsync.id
    private_ip_address_allocation = "Dynamic"
    public_ip_address_id          = azurerm_public_ip.fitsync.id
  }
}

resource "azurerm_network_interface_security_group_association" "fitsync" {
  network_interface_id      = azurerm_network_interface.fitsync.id
  network_security_group_id = azurerm_network_security_group.fitsync.id
}

resource "azurerm_linux_virtual_machine" "fitsync" {
  name                = "vm-fitsync-backend"
  resource_group_name = azurerm_resource_group.fitsync.name
  location            = azurerm_resource_group.fitsync.location
  size                = "Standard_B2ms"
  admin_username      = var.admin_username
  custom_data         = base64encode(file("${path.module}/cloud-init.yaml"))

  network_interface_ids = [
    azurerm_network_interface.fitsync.id
  ]

  disable_password_authentication = true

  admin_ssh_key {
    username   = var.admin_username
    public_key = file(pathexpand(var.ssh_public_key_path))
  }

  os_disk {
    caching              = "ReadWrite"
    storage_account_type = "Standard_LRS"
    disk_size_gb         = 30
  }

  source_image_reference {
    publisher = "Canonical"
    offer     = "0001-com-ubuntu-server-jammy"
    sku       = "22_04-lts-gen2"
    version   = "latest"
  }

  boot_diagnostics {}

  tags = local.common_tags
}
