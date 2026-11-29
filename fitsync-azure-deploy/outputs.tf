output "resource_group_name" {
  value = azurerm_resource_group.fitsync.name
}

output "vm_public_ip" {
  value = azurerm_public_ip.fitsync.ip_address
}

output "ssh_command" {
  value = "ssh ${var.admin_username}@${azurerm_public_ip.fitsync.ip_address}"
}

output "gateway_url" {
  value = "http://${azurerm_public_ip.fitsync.ip_address}:8080"
}
