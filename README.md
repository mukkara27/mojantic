Agentic SDLC Automation: URL Shortener

1.Executive Response
I have built a prototype application using Spring Boot Framework  and GitHub workflows to build and deploy application into Docker container.
GitHub Location: https://github.com/mukkara27/mojantic
Configured ADLC lifecycle with help of GitHub workflows and Python agents those use GitHub Copilot SDK.
 

2. Objectives and success criteria
Developed initial application using GitHub copilot locally with minimum requirements and added all scoped scenarios and executed them using GitHub workflows.


3.  Proposed Architecture.
Framework: Spring Boot 4 / Java 17 layered 
Database: MySQL through Spring Data JPA
Agents: Python using GitHub copilot



4. API Details
- `GET /api/v1/aurls/{path}` — Gets matching URLs.
- `POST /api/v1/surl` — Creates a short URL.
- `GET /api/v1/surl/{shortUrl}` — Redirects to the original URL.
- `GET /api/v1/surl/{shortUrl}/metrics` — Gets short URL call count.
- `GET /api/v1/surl/most-used` — Gets the most-used short URL.

Three demonstration scenarios
Greenfield scenarios:  Implemented this scenario through Run new feature GitHub workflow.
Workflow triggers new_feature_agent.py python AI agent which is ai_agent folder
Agent will read requirement defined in a text file and implement all necessary changes in the code. 
 



Brownfield Scnerios:
Implemented this scenario through Bug fix GitHub workflow.
Workflow triggers bug_fix_agent.py_python AI agent.
Agent will read requirement defined in a text file and implement all necessary changes in the code. 
 
Test and documentation improvements: 
Implemented Test Execution Workflow which triggersexecute_testcases.py which Run all test cases using mvn test command. Also implement missing test cases/test suites.
 




