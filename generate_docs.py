import sys
import subprocess

def install(package):
    subprocess.check_call([sys.executable, "-m", "pip", "install", package, "--user"])

try:
    import docx
except ImportError:
    install('python-docx')
    import docx

from docx import Document
from docx.shared import Pt, RGBColor
from docx.enum.text import WD_COLOR_INDEX

doc = Document()

# Main Title
title = doc.add_heading('Finance Dashboard API Documentation', 0)
title.alignment = 1

doc.add_paragraph("This document outlines the REST API endpoints available in the Finance Dashboard backend. All endpoints respond with a standard JSON envelope format.")

doc.add_heading('Standard Response Envelope', level=2)
doc.add_paragraph("{\n  \"success\": true/false,\n  \"message\": \"Detailed message\",\n  \"data\": { ... }\n}", style='Intense Quote')

# Helper function
def add_endpoint(doc, name, method, url, description, request_body=None, response_body=None):
    h = doc.add_heading(name, level=2)
    p = doc.add_paragraph()
    r = p.add_run(f"[{method}] ")
    r.bold = True
    if method == "GET": r.font.color.rgb = RGBColor(0, 128, 0)
    elif method == "POST": r.font.color.rgb = RGBColor(0, 0, 255)
    elif method == "PUT": r.font.color.rgb = RGBColor(255, 165, 0)
    elif method == "DELETE": r.font.color.rgb = RGBColor(255, 0, 0)
    
    r_url = p.add_run(url)
    r_url.font.highlight_color = WD_COLOR_INDEX.GRAY_25
    
    doc.add_paragraph(description)
    
    if request_body:
        doc.add_heading('Request Body', level=3)
        doc.add_paragraph(request_body, style='Intense Quote')
        
    if response_body:
        doc.add_heading('Success Response', level=3)
        doc.add_paragraph(response_body, style='Intense Quote')
        
    doc.add_paragraph("_" * 50)

doc.add_heading('1. Authentication', level=1)

add_endpoint(doc, "Register User", "POST", "/api/auth/register", 
             "Registers a new user with default VIEWER role.",
             "{\n  \"username\": \"johndoe\",\n  \"email\": \"john@example.com\",\n  \"password\": \"securePASS123\",\n  \"fullName\": \"John Doe\"\n}",
             "{\n  \"success\": true,\n  \"message\": \"User registered successfully\",\n  \"data\": {\n    \"token\": \"eyJhbG...\",\n    \"username\": \"johndoe\",\n    \"roles\": [\"VIEWER\"]\n  }\n}")

add_endpoint(doc, "Login", "POST", "/api/auth/login", 
             "Authenticates user credentials and returns a JWT token.",
             "{\n  \"username\": \"johndoe\",\n  \"password\": \"securePASS123\"\n}",
             "{\n  \"success\": true,\n  \"message\": \"Login successful\",\n  \"data\": {\n    \"token\": \"eyJhbG...\",\n    \"username\": \"johndoe\",\n    \"roles\": [\"VIEWER\"]\n  }\n}")

doc.add_heading('2. Financial Records (header: Authorization: Bearer <token>)', level=1)

add_endpoint(doc, "Create Transaction", "POST", "/api/transactions", 
             "Creates a new income or expense transaction. (Requires ADMIN role)",
             "{\n  \"amount\": 5000.00,\n  \"type\": \"INCOME\",\n  \"category\": \"Salary\",\n  \"date\": \"2024-03-01\",\n  \"description\": \"March Salary\"\n}",
             "{\n  \"success\": true,\n  \"message\": \"Transaction created successfully\",\n  \"data\": { \"id\": 1, \"amount\": 5000.00, ... }\n}")

add_endpoint(doc, "Get All Transactions", "GET", "/api/transactions?type=INCOME&page=0&size=10", 
             "Retrieves a paginated list of transactions. Supports optional filters: type, category, startDate, endDate. Users see only their own records; ADMIN sees all.",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": {\n    \"content\": [ { \"id\": 1, ... } ],\n    \"totalElements\": 1\n  }\n}")

add_endpoint(doc, "Get Transaction by ID", "GET", "/api/transactions/{id}", 
             "Retrieves a single transaction by ID.",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": { \"id\": 1, ... }\n}")

add_endpoint(doc, "Update Transaction", "PUT", "/api/transactions/{id}", 
             "Updates an existing transaction. (Requires ADMIN role)",
             "{\n  \"amount\": 5500.00,\n  \"type\": \"INCOME\",\n  \"category\": \"Salary\",\n  \"date\": \"2024-03-01\",\n  \"description\": \"Updated March Salary\"\n}",
             "{\n  \"success\": true,\n  \"message\": \"Transaction updated successfully\",\n  \"data\": { \"id\": 1, \"amount\": 5500.00, ... }\n}")

add_endpoint(doc, "Delete Transaction", "DELETE", "/api/transactions/{id}", 
             "Soft deletes a transaction. (Requires ADMIN role)",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Transaction deleted successfully\",\n  \"data\": null\n}")


doc.add_heading('3. Dashboard Analytics', level=1)

add_endpoint(doc, "Get Summary", "GET", "/api/dashboard/summary", 
             "Gets total income, total expenses, and net balance.",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": {\n    \"totalIncome\": 5000.00,\n    \"totalExpenses\": 150.50,\n    \"netBalance\": 4849.50\n  }\n}")

add_endpoint(doc, "Get Category Totals", "GET", "/api/dashboard/category-totals", 
             "Gets total amount grouped by category.",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": [\n    { \"category\": \"Salary\", \"total\": 5000.00 }\n  ]\n}")

add_endpoint(doc, "Get Monthly Trends", "GET", "/api/dashboard/monthly-trends", 
             "Gets income, expenses, and net balance grouped by year and month.",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": [\n    { \"year\": 2024, \"month\": 3, \"totalIncome\": 5000.00, \"totalExpenses\": 150.50, \"netBalance\": 4849.50 }\n  ]\n}")

add_endpoint(doc, "Get Recent Transactions", "GET", "/api/dashboard/recent-transactions?count=5", 
             "Gets the most recent N transactions (defaults to 10).",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": [ { \"id\": 1, ... } ]\n}")

doc.add_heading('4. User Management (ADMIN Only)', level=1)

add_endpoint(doc, "Get All Users", "GET", "/api/users", 
             "Retrieves a paginated list of all users.",
             None,
             "{\n  \"success\": true,\n  \"message\": \"Success\",\n  \"data\": { \"content\": [...], \"totalElements\": 1 }\n}")

add_endpoint(doc, "Assign Roles", "PUT", "/api/users/{id}/roles", 
             "Assigns one or multiple roles to a user.",
             "{\n  \"roles\": [\"ADMIN\", \"ANALYST\"]\n}",
             "{\n  \"success\": true,\n  \"message\": \"Roles assigned successfully\",\n  \"data\": { \"roles\": [\"ADMIN\", \"ANALYST\"] }\n}")

add_endpoint(doc, "Change User Status", "PUT", "/api/users/{id}/status", 
             "Activates or deactivates a user.",
             "{\n  \"status\": \"INACTIVE\"\n}",
             "{\n  \"success\": true,\n  \"message\": \"User status updated successfully\",\n  \"data\": { \"status\": \"INACTIVE\" }\n}")

doc.save('Finance_Dashboard_API_Docs.docx')
print("DOCX file created successfully!")
