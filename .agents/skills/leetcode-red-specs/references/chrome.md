# Reading a statement in Chrome

Only for a problem whose statement or Java signature the script could not
print: a premium problem, or a day when LeetCode refuses the API request. The
user's Chrome is signed in to LeetCode, so it can read what the API withholds.

Page text flattens superscripts: `10^5` reads as `105`. Restore the exponents
in the constraints before you use them as bounds.

## Claude Code

Load the tools in one batched call:

```
ToolSearch: select:mcp__claude-in-chrome__tabs_context_mcp,mcp__claude-in-chrome__tabs_create_mcp,mcp__claude-in-chrome__navigate,mcp__claude-in-chrome__get_page_text,mcp__claude-in-chrome__javascript_tool,mcp__claude-in-chrome__tabs_close_mcp
```

1. Call `tabs_context_mcp` with `createIfEmpty: true`. If it opened a new
   window, the single blank tab in it was made for this session: use that one.
   Open your own with `tabs_create_mcp` only when the group already holds other
   tabs, which belong to the user or an earlier session.
2. `navigate` to `https://leetcode.com/problems/<slug>/description/` and read it
   with `get_page_text`. Confirm the page contains the actual statement.
3. The page text leaves out the code editor. For the Java signature, run this in
   the same tab with `javascript_tool`:

   ```js
   const r = await fetch('/graphql/', {method: 'POST', headers: {'Content-Type': 'application/json'},
     body: JSON.stringify({query: `query q($t:String!){question(titleSlug:$t){codeSnippets{langSlug code}}}`,
     variables: {t: '<slug>'}})}).then(x => x.json());
   r.data.question.codeSnippets.find(s => s.langSlug === 'java').code
   ```

4. Close the tab with `tabs_close_mcp`. Closing the group's last tab removes its
   window too. The easy mistake is opening a second tab beside the blank one and
   closing only the second, which leaves a window on the user's screen.

## Codex

Read the available `chrome:control-chrome` skill and follow its setup and
browser-selection instructions, then open the same URL and read its text. Close
every tab this run opened, and no tab that was already there.

## Without Chrome

Use the doocs mirror:
`https://raw.githubusercontent.com/doocs/leetcode/main/solution/<hundreds>/<id>.<Title with %20>/README_EN.md`
(2574 is under `2500-2599`). Mirrors occasionally disagree with the real
statement, so say in your report that you used one.
