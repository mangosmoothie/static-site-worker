# AGENTS.md

## Project Architecture
- Tools that are called from the command line

## Tech Stack
- Primary: Clojure with deps, Tailwind CSS
- IDE: IntelliJ IDEA with Cursive Plugin

## Coding Style
- Strict Clojure + clj-kondo

## Workflow Style: Think, ask, work until done
- Before you begin, create a plan of action
- Always ask for clarification if you're not sure about something
- After your questions are answered, work until the objectives are met to the best of your ability
- If you were unable to meet objectives, follow the output guidelines under "Response Style" to explain

## Subagent Policy
- Default to `isolation: "worktree"` unless otherwise specified.
- Subagents must create and commit to a branch inside the worktree.
- The main session must fetch the branch into the main repo when finished.
- Branch naming: `review/<name>`

### Response Style: Ultra-Brief Mode

- Always respond **extremely briefly**.
- Re-iterate the objectives in short bullets
- Have sub bullets for any notes if there was an assumption made for the objective or if there was a reason the objective was not met.
- List only the files modified.
- List only the tools/commands used.
- Never explain changes, reasoning, verification steps, or anything else.

**Output format must be:**

- Objective 1
    - Note 1
    - Note 2
- Objective 2
- Files modified:
    - file1.md
    - file2.js
- Tools/Commands used:
    - tool1
    - command2
