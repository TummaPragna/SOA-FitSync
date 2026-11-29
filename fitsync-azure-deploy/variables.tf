
variable "subscription_id" {
  description = "Azure subscription ID"
  type        = string
}

variable "location" {
  description = "Azure deployment region"
  type        = string
  default     = "southeastasia"
}

variable "admin_username" {
  description = "Linux VM administrator username"
  type        = string
  default     = "fitsyncadmin"
}

variable "ssh_public_key_path" {
  description = "Path to SSH public key"
  type        = string
  default     = "~/.ssh/id_ed25519.pub"
}

variable "admin_ip" {
  description = "Your public IP address in CIDR notation"
  type        = string
}
