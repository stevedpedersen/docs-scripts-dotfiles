# Windows Server Cheat-Sheet

## Evaluation Status

| Command | Description |
| --- | --- |
| `slmgr /dlv` | View Windows Server Evaluation Status |
| `slmgr /rearm` | Rearm Windows Server Evaluation |
| `slmgr /ato` | Activate Windows Server Evaluation |

## Licensing

| Command | Description |
| --- | --- |
| `slmgr /ipk <key>` | Install a Windows Server product key |
| `slmgr /ato` | Activate Windows Server with a product key |
| `slmgr /upk` | Uninstall the product key |
| `slmgr /dli` | Display the current license information |
| `slmgr /dlv` | Display detailed license information |




# Windows DNS Server

In Windows Server, DNS is a server role that you can install by using Server Manager or Windows PowerShell commands. If you are installing a new Active Directory forest and domain, DNS is automatically installed with Active Directory as the Global Catalogue server for the forest and domain.

---
## Install Windows DNS Server role
```powershell
Install-WindowsFeature -Name DNS -IncludeManagementTools
```

---
## Manage DNS Server via PowerShell

**List available DNS Servers**
```powershell
Get-Module DNSServer -ListAvailable
```

**Show current DNS Records in Zone**
```powershell
Get-DnsServerResourceRecord -ZoneName <your-dns-zone>
```

### Get/Create/Modify DNS Record

**Show DNS Record** 
```powershell
Get-DnsServerResourceRecord -ZoneName <your-dns-zone> -Name <dns-name>
```

**Delete DNS Record**
```powershell
Get-DnsServerResourceRecord -ZoneName <your-dns-zone> -Name <dns-name> | Remove-DnsServerResourceRecord -ZoneName <your-dns-zone>
```

**Add DNS Record**
```
Add-DnsServerResourceRecordA -Name <dns-name> -ZoneName <your-dns-zone> -AllowUpdateAny -IPv4Address <ip-address> -TimeToLive <ttl>
```
