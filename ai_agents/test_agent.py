import asyncio
import os
from copilot import CopilotClient,PermissionHandler
from pathlib import Path

async def generate_spring_tests(project_path: str, target_package: str, skill_path: str):
    # Initialize and start the Copilot agent runtime
    client = CopilotClient()
    await client.start()

    try:
        # Create an agent session configured with your custom Spring Boot skill
        session = await client.create_session(
            model="auto",
            skill_directories=[skill_path],
            working_directory=project_path,
            on_permission_request=PermissionHandler.approve_all,
            )

        prompt = f"""
        Analyze all Java classes in `{project_path}/src/main/java/{target_package}`  
        (Services, Controllers, and Utilities).

        For each class that lacks comprehensive unit tests:
        1. Create a corresponding `*Test.java` class in `src/test/java/{target_package}`.
        2. Cover happy paths, null/empty inputs, boundary values, and thrown exceptions.
        3. Execute the test suite using Maven or Gradle to verify all tests compile and pass.
        4. Provide a summary of generated test files and any edge cases discovered.
        """

        print("Starting Spring Boot Test Agent...\n")
        response = await session.send_and_wait(prompt, timeout=300.0)
        print("\n--- Agent Summary ---")
        print(response.data.content)

    finally:
        await client.stop()

if __name__ == "__main__":
    # Point to your Spring Boot root folder and package path
    PROJECT_DIR = "C:/Users/mukka/AI_WORKSPACE_BRANCH/mojantic"
    SKILL_DIR = "C:/Users/mukka/AI_WORKSPACE_BRANCH/mojantic/ai_agents/qa_skill"
    PACKAGE_PATH = "com/mojentic/api"
    
    asyncio.run(generate_spring_tests(PROJECT_DIR, PACKAGE_PATH, SKILL_DIR ))