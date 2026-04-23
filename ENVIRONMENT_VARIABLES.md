# Environment Variables Configuration

## Database Credentials Security

This project uses **environment variables** to store sensitive database credentials instead of hardcoding them in `application.properties`.

## Required Environment Variables

### For Development (Local)
You can use the **default values** in `application.properties` for local development, OR set these environment variables:

| Variable | Default Value | Description |
|----------|--------------|-------------|
| `DB_URL` | `jdbc:mysql://localhost:3306/inventorydb?...` | Database connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | `Wimpykid1998` | Database password |

### For Production
**ALWAYS set these environment variables** - never use defaults in production!

## How to Set Environment Variables

### Option 1: Set in Terminal (Temporary - lasts until terminal closes)

**Windows:**
```cmd
set DB_PASSWORD=your_secure_password
set DB_USERNAME=your_username
set DB_URL=jdbc:mysql://your-host:3306/your-database
```

**Linux/Mac:**
```bash
export DB_PASSWORD=your_secure_password
export DB_USERNAME=your_username
export DB_URL=jdbc:mysql://your-host:3306/your-database
```

### Option 2: Create .env File (Recommended for Development)

1. Create a file named `.env` in the `backend/` directory
2. Add your variables:
   ```
   DB_PASSWORD=your_secure_password
   DB_USERNAME=your_username
   DB_URL=jdbc:mysql://localhost:3306/inventorydb?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
   ```
3. **IMPORTANT:** Add `.env` to `.gitignore` to prevent committing it!

### Option 3: Set in IDE (IntelliJ IDEA / Eclipse)

**IntelliJ IDEA:**
1. Run → Edit Configurations
2. Select your Spring Boot configuration
3. Environment variables → Add:
   - `DB_PASSWORD=your_password`
   - `DB_USERNAME=your_username`

**Eclipse:**
1. Right-click project → Run As → Run Configurations
2. Environment tab → Add variables

### Option 4: Set in Production Server

**Docker:**
```yaml
environment:
  - DB_PASSWORD=your_secure_password
  - DB_USERNAME=your_username
```

**Linux Systemd Service:**
```ini
[Service]
Environment="DB_PASSWORD=your_secure_password"
Environment="DB_USERNAME=your_username"
```

**Cloud Platforms (AWS, Heroku, etc.):**
- Use their environment variable configuration UI
- Set variables through their dashboard/CLI

## Security Best Practices

✅ **DO:**
- Use environment variables for all sensitive data
- Use strong, unique passwords for production
- Rotate passwords regularly
- Use different credentials for dev/staging/production
- Add `.env` to `.gitignore`

❌ **DON'T:**
- Commit `.env` files to version control
- Share passwords in chat/email
- Use default passwords in production
- Hardcode credentials in code

## Testing

After setting environment variables, restart your Spring Boot application. The application will:
1. First check for environment variables
2. If not found, use defaults from `application.properties`
3. Log which database it's connecting to (check console output)

## Troubleshooting

**Problem:** Application can't connect to database
- Check if environment variables are set: `echo $DB_PASSWORD` (Linux/Mac) or `echo %DB_PASSWORD%` (Windows)
- Verify database is running
- Check database credentials are correct

**Problem:** Still using default password
- Make sure you restarted the application after setting variables
- Check variable names match exactly (case-sensitive!)
- Verify no typos in variable names

