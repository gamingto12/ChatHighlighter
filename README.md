# ChatHighlighter

Fabric mod that allows you to highlight specific users in chat. Whether it's for moderation or general purpose, you won't need to go hunting in your chat box anymore. With an in-game GUI, you can configure the mod to your preferences. The highlighter supports more than one user and each user can have their own colored highlight in your chatbox. 


## Using it
Press **H** (the default) in game (rebind under Options > Controls > Key Binds). Type a player's name, pick a color or type a hex code, and press Save. The list is stored in `config/chathighlighter.json`.

You can also use the `/highlight` command to quickly add a user to the list. It goes a little something like this:
* `/highlight add <player> <color>`
* `/highlight remove <player>`

`<color>` can be just a simple word like "red" or "aqua", it can also be something like `gradient:red:blue:red` like a MiniMessage tag, or it can be a hexadecimal code such as `FF00CC`

A message counts as someone's if their name appears before the message itself, as in `<Name> hi`, `[Rank] Name: hi` or `Name » hi` or `[Rank] Name -> hi`. If a server shows a nickname, add the nickname.
