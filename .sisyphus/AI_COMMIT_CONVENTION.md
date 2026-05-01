# Git Commit Convention (AI-Readable)

**CRITICAL**: You MUST follow this convention for ALL git commits.

## Format
`<type>(<scope>): <subject>`

### Types
- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation only changes
- `style`: Changes that do not affect the meaning of the code (white-space, formatting, missing semi-colons, etc)
- `refactor`: A code change that neither fixes a bug nor adds a feature
- `perf`: A code change that improves performance
- `test`: Adding missing tests or correcting existing tests
- `chore`: Changes to the build process or auxiliary tools and libraries such as documentation generation

### Scope (Optional)
- The scope should be a noun describing a section of the codebase surrounded by parenthesis, e.g., `(auth)`, `(api)`, `(ui)`, `(button)`.

### Subject
- Use the imperative, present tense: "change" not "changed" nor "changes".
- Don't capitalize the first letter.
- No dot (.) at the end.
- MAX 50 characters.

### Breaking Changes
- Indicate breaking changes with a `!` after the type/scope, e.g., `feat(api)!: redesign user response`.
- Footer MUST contain `BREAKING CHANGE: <description>`.

## Examples
- `feat(auth): add google login support`
- `fix(button): prevent double click submission`
- `docs: update readme with setup instructions`
- `style: format code with prettier`
- `refactor(utils): simplify date parsing logic`
