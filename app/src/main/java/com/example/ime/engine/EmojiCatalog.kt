package com.example.ime.engine

import java.util.Locale

enum class EmojiCategoryId(val titleBn: String, val titleEn: String) {
    RECENT("সাম্প্রতিক", "Recent"),
    SMILEYS_PEOPLE("স্মাইলি ও মানুষ", "Smileys & People"),
    ANIMALS_NATURE("প্রাণী ও প্রকৃতি", "Animals & Nature"),
    FOOD_DRINK("খাবার ও পানীয়", "Food & Drink"),
    ACTIVITIES("খেলা ও উৎসব", "Activities"),
    TRAVEL_PLACES("ভ্রমণ ও স্থান", "Travel & Places"),
    OBJECTS("বস্তু ও পোশাক", "Objects"),
    SYMBOLS("চিহ্ন ও প্রতীক", "Symbols"),
    FLAGS("পতাকা", "Flags"),
}

data class EmojiSection(
    val id: EmojiCategoryId,
    val emojis: List<String>,
)

data class EmojiSearchGroup(
    val label: String,
    val keywords: List<String>,
    val emojis: List<String>,
)

object EmojiCatalog {

    private fun codePointList(raw: String): List<String> {
        // Parse space-separated clean emoji tokens into a deduplicated list
        return raw.trim()
            .split(Regex("\\s+"))
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()
    }

    private fun countryCodeToFlag(iso2: String): String? {
        if (iso2.length != 2) return null
        val c1 = iso2[0].uppercaseChar()
        val c2 = iso2[1].uppercaseChar()
        if (c1 !in 'A'..'Z' || c2 !in 'A'..'Z') return null
        val cp1 = 0x1F1E6 + (c1 - 'A')
        val cp2 = 0x1F1E6 + (c2 - 'A')
        return String(Character.toChars(cp1)) + String(Character.toChars(cp2))
    }

    val smileysAndPeople: List<String> = codePointList(
        """
        😀 😃 😄 😁 😆 😅 🤣 😂 🙂 🙃 🫠 😉 😊 😇 🥰 😍 🤩 😘 😗 ☺️ 😚 😙 🥲
        😋 😛 😜 🤪 😝 🤑 🤗 🤭 🫢 🫣 🤔 🫡 🤐 🤨 😐 😑 😶 🫥 😏 😒 🙄 😬 😮‍💨 🤥
        🫨 😌 😔 😪 🤤 😴 😷 🤒 🤕 🤢 🤮 🤧 🥵 🥶 🥴 😵 😵‍💫 🤯 🤠 🥳 🥸 😎 🤓 🧐
        😕 🫤 😟 🙁 ☹️ 😮 😯 😲 😳 🥺 🥹 😦 😧 😨 😰 😥 😢 😭 😱 😖 😣 😞 😓 😩 😫
        🥱 😤 😡 😠 🤬 😈 👿 💀 ☠️ 💩 🤡 👹 👺 👻 👽 👾 🤖 😺 😸 😹 😻 😼 😽 🙀 😿 😾
        🙈 🙉 🙊 💋 💌 💘 💝 💖 💗 💓 💞 💕 💟 ❣️ 💔 ❤️‍🔥 ❤️‍🩹 ❤️ 🩷 🧡 💛 💚 💙 🩵 💜 🤎 🖤 🩶 🤍
        💯 💢 💥 💫 💦 💨 🕳️ 💣 💬 👁️‍🗨️ 🗨️ 🗯️ 💭 💤
        👋 🤚 🖐️ ✋ 🖖 🫱 🫲 🫳 🫴 🫷 🫸 👌 🤌 🤏 ✌️ 🤞 🫰 🤟 🤘 🤙 👈 👉 👆 🖕 👇 ☝️ 🫵
        👍 👎 ✊ 👊 🤛 🤜 👏 🙌 🫶 👐 🤲 🤝 🙏 ✍️ 💅 🤳 💪 🦾 🦵 🦿 🦶 👂 🦻 👃 🧠
        🫀 🫁 🦷 🦴 👀 👁️ 👅 👄 🫦
        👶 👧 🧒 👦 👩 🧑 👨 👩‍🦱 🧑‍🦱 👨‍🦱 👩‍🦰 🧑‍🦰 👨‍🦰 👱‍♀️ 👱 👱‍♂️ 👩‍🦳 🧑‍🦳 👨‍🦳 👩‍🦲 🧑‍🦲 👨‍🦲
        🧔‍♀️ 🧔 🧔‍♂️ 👵 🧓 👴 👲 👳‍♀️ 👳 👳‍♂️ 🧕 👮‍♀️ 👮 👮‍♂️ 👷‍♀️ 👷 👷‍♂️ 💂‍♀️ 💂 💂‍♂️
        🕵️‍♀️ 🕵️ 🕵️‍♂️ 👩‍⚕️ 🧑‍⚕️ 👨‍⚕️ 👩‍🌾 🧑‍🌾 👨‍🌾 👩‍🍳 🧑‍🍳 👨‍🍳 👩‍🎓 🧑‍🎓 👨‍🎓 👩‍🎤 🧑‍🎤 👨‍🎤 👩‍🏫 🧑‍🏫 👨‍🏫
        👩‍🏭 🧑‍🏭 👨‍🏭 👩‍💻 🧑‍💻 👨‍💻 👩‍💼 🧑‍💼 👨‍💼 👩‍🔧 🧑‍🔧 👨‍🔧 👩‍🔬 🧑‍🔬 👨‍🔬 👩‍🎨 🧑‍🎨 👨‍🎨
        👩‍🚒 🧑‍🚒 👨‍🚒 👩‍✈️ 🧑‍✈️ 👨‍✈️ 👩‍🚀 🧑‍🚀 👨‍🚀 👩‍⚖️ 🧑‍⚖️ 👨‍⚖️ 👰‍♀️ 👰 👰‍♂️ 🤵‍♀️ 🤵 🤵‍♂️
        👸 🫅 🤴 🥷 🦸‍♀️ 🦸 🦸‍♂️ 🦹‍♀️ 🦹 🦹‍♂️ 🤶 🧑‍🎄 🎅 🧙‍♀️ 🧙 🧙‍♂️ 🧝‍♀️ 🧝 🧝‍♂️ 🧌
        🧛‍♀️ 🧛 🧛‍♂️ 🧟‍♀️ 🧟 🧟‍♂️ 🧞‍♀️ 🧞 🧞‍♂️ 🧜‍♀️ 🧜 🧜‍♂️ 🧚‍♀️ 🧚 🧚‍♂️ 👼
        🤰 🫄 🫃 🤱 👩‍🍼 🧑‍🍼 👨‍🍼 🙇‍♀️ 🙇 🙇‍♂️ 💁‍♀️ 💁 💁‍♂️ 🙅‍♀️ 🙅 🙅‍♂️ 🙆‍♀️ 🙆 🙆‍♂️ 🙋‍♀️ 🙋 🙋‍♂️
        🧏‍♀️ 🧏 🧏‍♂️ 🤦‍♀️ 🤦 🤦‍♂️ 🤷‍♀️ 🤷 🤷‍♂️ 🙎‍♀️ 🙎 🙎‍♂️ 🙍‍♀️ 🙍 🙍‍♂️ 💇‍♀️ 💇 💇‍♂️ 💆‍♀️ 💆 💆‍♂️
        🧖‍♀️ 🧖 🧖‍♂️ 💃 🕺 👯‍♀️ 👯 👯‍♂️ 🕴️ 👩‍🦯 🧑‍🦯 👨‍🦯 👩‍🦼 🧑‍🦼 👨‍🦼 👩‍🦽 🧑‍🦽 👨‍🦽
        🚶‍♀️ 🚶 🚶‍♂️ 🏃‍♀️ 🏃 🏃‍♂️ 🧍‍♀️ 🧍 🧍‍♂️ 🧎‍♀️ 🧎 🧎‍♂️ 🧗‍♀️ 🧗 🧗‍♂️ 🤺 🏇 ⛷️ 🏂
        🏌️‍♀️ 🏌️ 🏌️‍♂️ 🏄‍♀️ 🏄 🏄‍♂️ 🚣‍♀️ 🚣 🚣‍♂️ 🏊‍♀️ 🏊 🏊‍♂️ ⛹️‍♀️ ⛹️ ⛹️‍♂️ 🏋️‍♀️ 🏋️ 🏋️‍♂️
        🚴‍♀️ 🚴 🚴‍♂️ 🚵‍♀️ 🚵 🚵‍♂️ 🤸‍♀️ 🤸 🤸‍♂️ 🤼‍♀️ 🤼 🤼‍♂️ 🤽‍♀️ 🤽 🤽‍♂️ 🤾‍♀️ 🤾 🤾‍♂️ 🤹‍♀️ 🤹 🤹‍♂️
        🧘‍♀️ 🧘 🧘‍♂️ 🛀 🛌 👭 👫 👬 💏 💑 🫂 🗣️ 👤 👥 👣 👪 👨‍👩‍👦 👨‍👩‍👧 👨‍👩‍👧‍👦 👨‍👩‍👦‍👦 👨‍👩‍👧‍👧
        """
    )

    val animalsAndNature: List<String> = codePointList(
        """
        🐵 🐒 🦍 🦧 🐶 🐕 🦮 🐕‍🦺 🐩 🐺 🦊 🦝 🐱 🐈 🐈‍⬛ 🦁 🐯 🐆 🐴 🐎 🦄 🦓 🦌 🦬
        🐮 🐂 🐃 🐄 🐷 🐖 🐗 🐽 🐏 🐑 🐐 🐪 🐫 🦙 🦒 🐘 🦣 🦏 🦛 🐭 🐁 🐀 🐹 🐰 🐇
        🐿️ 🦫 🦔 🦇 🐻 🐻‍❄️ 🐨 🐼 🦥 🦦 🦨 🦘 🦡 🐾
        🦃 🐔 🐓 🐣 🐤 🐥 🐦 🐧 🕊️ 🦅 🦆 🦢 🦉 🦤 🪶 🦩 🦚 🦜 🐦‍⬛ 🪽 🪿
        🐸 🐊 🐢 🦎 🐍 🐲 🐉 🦕 🦖 🐳 🐋 🐬 🦭 🐟 🐠 🐡 🦈 🐙 🐚 🪸 🪼
        🐌 🦋 🐛 🐜 🐝 🪲 🐞 🦗 🪳 🕷️ 🕸️ 🦂 🦟 🪰 🪱 🦠
        💐 🌸 💮 🪷 🏵️ 🌹 🥀 🌺 🌻 🌼 🌷 🪻 🌱 🪴 🌲 🌳 🌴 🌵 🌾 🌿 ☘️ 🍀 🍁 🍂 🍃
        🪹 🪺 🍄 🪵 🪨
        🌑 🌒 🌓 🌔 🌕 🌖 🌗 🌘 🌙 🌚 🌛 🌜 🌡️ ☀️ 🌝 🌞 🪐 ⭐ 🌟 🌠 🌌 ☁️ ⛅ ⛈️
        🌤️ 🌥️ 🌦️ 🌧️ 🌨️ 🌩️ 🌪️ 🌫️ 🌬️ 🌀 🌈 🌂 ☂️ ☔ ⛱️ ⚡ ❄️ ☃️ ⛄ ☄️ 🔥 💧 🌊
        """
    )

    val foodAndDrink: List<String> = codePointList(
        """
        🍇 🍈 🍉 🍊 🍋 🍋‍🟩 🍌 🍍 🥭 🍎 🍏 🍐 🍑 🍒 🍓 🫐 🥝 🍅 🫒 🥥 🥑 🍆 🥔 🥕
        🌽 🌶️ 🫑 🥒 🥬 🥦 🧄 🧅 🥜 🫘 🌰 🫚 🫛
        🍞 🥐 🥖 🫓 🥨 🥯 🥞 🧇 🧀 🍖 🍗 🥩 🥓 🍔 🍟 🍕 🌭 🥪 🌮 🌯 🫔 🥙 🧆
        🥚 🍳 🥘 🍲 🫕 🥣 🥗 🍿 🧈 🧂 🥫
        🍱 🍘 🍙 🍚 🍛 🍜 🍝 🍠 🍢 🍣 🍤 🍥 🥮 🍡 🥟 🥠 🥡 🦀 🦞 🦐 🦑 🦪
        🍦 🍧 🍨 🍩 🍪 🎂 🍰 🧁 🥧 🍫 🍬 🍭 🍮 🍯
        🍼 🥛 ☕ 🫖 🍵 🍶 🍾 🍷 🍸 🍹 🍺 🍻 🥂 🥃 🫗 🥤 🧋 🧃 🧉 🧊
        🥢 🍽️ 🍴 🥄 🔪 🫙 🏺
        """
    )

    val activities: List<String> = codePointList(
        """
        🎃 🎄 🎆 🎇 🧨 ✨ 🎈 🎉 🎊 🎋 🎍 🎎 🎏 🎐 🎑 🧧 🎀 🎁 🎗️ 🎟️ 🎫
        🎖️ 🏆 🏅 🥇 🥈 🥉
        ⚽ ⚾ 🥎 🏀 🏐 🏈 🏉 🎾 🥏 🎳 🏏 🏑 🏒 🥍 🏓 🏸 🥊 🥋 🥅 ⛳ ⛸️ 🎣 🤿 🎽 🎿 🛷 🥌
        🎯 🪀 🪁 🎱 🔮 🪄 🎮 🕹️ 🎰 🎲 🧩 🧸 🪅 🪩 🪆
        ♠️ ♥️ ♦️ ♣️ ♟️ 🃏 🀄 🎴
        🎭 🖼️ 🎨 🧵 🪡 🧶 🪢
        """
    )

    val travelAndPlaces: List<String> = codePointList(
        """
        🌍 🌎 🌏 🌐 🗺️ 🗾 🧭
        🏔️ ⛰️ 🌋 🗻 🏕️ 🏖️ 🏜️ 🏝️ 🏞️ 🏟️ 🏛️ 🏗️ 🧱 🪨 🪵 🛖 🏘️ 🏚️ 🏠 🏡 🏢 🏣 🏤 🏥 🏦 🏨 🏩 🏪 🏫 🏬 🏭 🏯 🏰 💒 🗼 🗽
        ⛪ 🕌 🛕 🕍 ⛩️ 🕋
        ⛲ ⛺ 🌁 🌃 🏙️ 🌄 🌅 🌆 🌇 🌉 ♨️ 🎠 🛝 🎡 🎢 💈 🎪
        🚂 🚃 🚄 🚅 🚆 🚇 🚈 🚉 🚊 🚝 🚞 🚋 🚌 🚍 🚎 🚐 🚑 🚒 🚓 🚔 🚕 🚖 🚗 🚘 🚙 🛻 🚚 🚛 🚜 🏎️ 🏍️ 🛵 🦽 🦼 🛺 🚲 🛴 🛹 🛼 🚏 🛣️ 🛤️ 🛢️ ⛽ 🛞 🚨 🚥 🚦 🛑 🚧
        ⚓ 🛟 ⛵ 🛶 🚤 🛳️ ⛴️ 🛥️ 🚢 ✈️ 🛩️ 🛫 🛬 🪂 💺 🚁 🚟 🚠 🚡 🛰️ 🚀 🛸
        🛎️ 🧳 ⌛ ⏳ ⌚ ⏰ ⏱️ ⏲️ 🕰️
        🕛 🕧 🕐 🕜 🕑 🕝 🕒 🕞 🕓 🕟 🕔 🕠 🕕 🕡 🕖 🕢 🕗 🕣 🕘 🕤 🕙 🕥 🕚 🕦
        """
    )

    val objects: List<String> = codePointList(
        """
        👓 🕶️ 🥽 🥼 🦺 👔 👕 👖 🧣 🧤 🧥 🧦 👗 👘 🥻 🩱 🩲 🩳 👙 👚 👛 👜 👝 🛍️ 🎒 🩴 👞 👟 🥾 🥿 👠 👡 🩰 👢
        👑 👒 🎩 🎓 🧢 🪖 ⛑️ 📿 💄 💍 💎
        🔇 🔈 🔉 🔊 📢 📣 📯 🔔 🔕 🎼 🎵 🎶 🎙️ 🎚️ 🎛️ 🎤 🎧 📻 🎷 🪗 🎸 🎹 🎺 🎻 🪕 🥁 🪘
        📱 📲 ☎️ 📞 📟 📠 🔋 🪫 🔌 💻 🖥️ 🖨️ ⌨️ 🖱️ 🖲️ 💽 💾 💿 📀 🧮 🎥 🎞️ 📽️ 🎬 📺 📷 📸 📹 📼 🔍 🔎 🕯️ 💡 🔦 🏮 🪔
        📔 📕 📖 📗 📘 📙 📚 📓 📒 📃 📜 📄 📰 🗞️ 📑 🔖 🏷️ 💰 🪙 💴 💵 💶 💷 💸 💳 🧾 💹
        ✉️ 📧 📨 📩 📤 📥 📦 📫 📪 📬 📭 📮 🗳️ ✏️ ✒️ 🖋️ 🖊️ 🖌️ 🖍️ 📝 💼 📁 📂 🗂️ 📅 📆 🗒️ 🗓️ 📇 📈 📉 📊 📋 📌 📍 📎 🖇️ 📏 📐 ✂️ 🗃️ 🗄️ 🗑️
        🔒 🔓 🔏 🔐 🔑 🗝️ 🔨 🪓 ⛏️ ⚒️ 🛠️ 🗡️ ⚔️ 💣 🪃 🏹 🛡️ 🪚 🔧 🪛🔩 ⚙️ 🗜️ ⚖️ 🦯 🔗 ⛓️ 🪝 🧰 🧲 🪜
        ⚗️ 🧪 🧫 🧬 🔬 🔭 📡 💉 🩸 💊 🩹 🩼 🩺 🩻 🚪 🛗 🪞 🪟 🛏️ 🛋️ 🪑 🚽 🪠 🚿 🛁 🪤 🪒 🧴 🧷 🧹 🧺 🧻 🪣 🧼 🫧 🪥 🧽 🧯 🛒
        🚬 ⚰️ 🪦 ⚱️ 🧿 🪬 🗿 🪧 🪪
        """
    )

    val symbols: List<String> = codePointList(
        """
        🏧 🚮 🚰 ♿ 🚹 🚺 🚻 🚼 🚾 🛂 🛃 🛄 🛅 ⚠️ 🚸 ⛔ 🚫 🚳 🚭 🚯 🚱 🚷 📵 🔞 ☢️ ☣️
        ⬆️ ↗️ ➡️ ↘️ ⬇️ ↙️ ⬅️ ↖️ ↕️ ↔️ ↩️ ↪️ ⤴️ ⤵️ 🔃 🔄 🔙 🔚 🔛 🔝 🔜
        🛐 ⚛️ 🕉️ ✡️ ☸️ ☯️ ✝️ ☦️ ☪️ ☮️ 🕎 🔯 🪯
        ♈ ♉ ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ⛎
        🔀 🔁 🔂 ▶️ ⏩ ⏭️ ⏯️ ◀️ ⏪ ⏮️ 🔼 ⏫ 🔽 ⏬ ⏸️ ⏹️ ⏺️ ⏏️ 🎦 🔅 🔆 📶 🛜 📳 📴
        ♀️ ♂️ ⚧️ ✖️ ➕ ➖ ➗ 🟰 ♾️ ‼️ ⁉️ ❓ ❔ ❕ ❗ 〰️ 💱 💲 ⚕️ ♻️ ⚜️ 🔱 📛 🔰 ⭕ ✅ ☑️ ✔️ ❌ ❎ ➰ ➿ 〽️ ✳️ ✴️ ❇️ ©️ ®️ ™️
        #️⃣ *️⃣ 0️⃣ 1️⃣ 2️⃣ 3️⃣ 4️⃣ 5️⃣ 6️⃣ 7️⃣ 8️⃣ 9️⃣ 🔟
        🔠 🔡 🔢 🔣 🔤 🅰️ 🆎 🅱️ 🆑 🆒 🆓 ℹ️ 🆔 Ⓜ️ 🆕 🆖 🅾️ 🆗 🅿️ 🆘 🆙 🆚
        🈁 🈂️ 🈷️ 🈶 🈯 🉐 🈹 🈚 🈲 🉑 🈸 🈴 🈳 ㊗️ ㊙️ 🈺 🈵
        🔴 🟠 🟡 🟢 🔵 🟣 🟤 ⚫ ⚪ 🟥 🟧 🟨 🟩 🟦 🟪 🟫 ⬛ ⬜ ◼️ ◻️ ◾ ◽ ▪️ ▫️
        🔶 🔷 🔸 🔹 🔺 🔻 💠 🔘 🔳 🔲
        """
    )

    val flags: List<String> by lazy {
        val priorityFlags = codePointList("🇧🇩 🇵🇸 🏁 🚩 🎌 🏴 🏳️ 🏳️‍🌈 🏳️‍⚧️ 🏴‍☠️ 🇸🇦 🇮🇳 🇵🇰 🇺🇸 🇬🇧 🇲🇾 🇦🇪 🇶🇦 🇨🇦 🇦🇺 🇯🇵 🇰🇷")
        val extraRegions = listOf("AC", "CP", "DG", "EA", "EU", "IC", "TA", "UN", "XK", "PS", "TW", "HK", "MO")
        val isoFlags = (Locale.getISOCountries().toList() + extraRegions)
            .distinct()
            .sorted()
            .mapNotNull { countryCodeToFlag(it) }
        (priorityFlags + isoFlags).distinct()
    }

    val allSectionsWithoutRecent: List<EmojiSection> by lazy {
        listOf(
            EmojiSection(EmojiCategoryId.SMILEYS_PEOPLE, smileysAndPeople),
            EmojiSection(EmojiCategoryId.ANIMALS_NATURE, animalsAndNature),
            EmojiSection(EmojiCategoryId.FOOD_DRINK, foodAndDrink),
            EmojiSection(EmojiCategoryId.ACTIVITIES, activities),
            EmojiSection(EmojiCategoryId.TRAVEL_PLACES, travelAndPlaces),
            EmojiSection(EmojiCategoryId.OBJECTS, objects),
            EmojiSection(EmojiCategoryId.SYMBOLS, symbols),
            EmojiSection(EmojiCategoryId.FLAGS, flags),
        )
    }

    val totalEmojiCount: Int by lazy {
        allSectionsWithoutRecent.sumOf { it.emojis.size }
    }

    val kaomojiList: List<String> = listOf(
        "(◕‿◕)", "(✿◠‿◠)", "(≧◡≦)", "(⁀ᗢ⁀)", "(´｡• ᵕ •｡`)", "(つ✧ω✧)つ",
        "(づ￣ ³￣)づ", "(｡♥‿♥｡)", "♥(ˆ⌣ˆԅ)", "( ˘ ³˘)♥", "(´▽`ʃ♡ƪ)", "♡(ŐωŐ人)",
        "¯\\_(ツ)_/¯", "╮(╯▽╰)╭", "(¬_¬)", "(；一_一)", "(⊙_⊙;)", "(°o°)",
        "(╯°□°）╯︵ ┻━┻", "┬─┬ノ( º _ ºノ)", "(ಥ﹏ಥ)", "(T_T)", "(;´༎ຶД༎ຶ`)", "(╥_╥)",
        "(ง •̀_•́)ง", "ᕦ(ò_óˇ)ᕤ", "(•̀ᴗ•́)و", "٩(◕‿◕｡)۶", "\\(^o^)/", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧",
        "(￣▽￣)ノ", "(*・ω・)ﾉ", "(⌒‿⌒)", "(◠‿◠)", "(^_~)", "(¬‿¬)",
        "(っ˘̩╭╮˘̩)っ", "(つд⊂)", "ʕ•ᴥ•ʔ", "(=^･ω･^=)", "▼・ᴥ・▼", "( •_•)>⌐■-■",
    )

    val searchGroups: List<EmojiSearchGroup> = listOf(
        EmojiSearchGroup(
            label = "হাসি / Smile",
            keywords = listOf("smile", "happy", "laugh", "lol", "haha", "hasi", "হাসি", "খুশি"),
            emojis = codePointList("😀 😃 😄 😁 😆 😅 🤣 😂 🙂 😉 😊 😇 🥰 😍 🤩 😋 😛 😜 🤪 🤗 🥳 😎"),
        ),
        EmojiSearchGroup(
            label = "ভালোবাসা / Love",
            keywords = listOf("love", "heart", "kiss", "romantic", "valobasha", "ভালোবাসা", "মন", "দিল"),
            emojis = codePointList("❤️ 🩷 🧡 💛 💚 💙 🩵 💜 🖤 🤍 🤎 💖 💗 💓 💞 💕 💘 💝 ❣️ ❤️‍🔥 💔 🥰 😍 😘 💋 🫶 🌹 💐"),
        ),
        EmojiSearchGroup(
            label = "কান্না / Sad",
            keywords = listOf("sad", "cry", "tears", "sorry", "kanna", "কান্না", "দুঃখ", "কষ্ট"),
            emojis = codePointList("🥺 🥹 😢 😭 😞 😔 😟 🙁 ☹️ 😣 😖 😫 😩 💔 😿 🫂"),
        ),
        EmojiSearchGroup(
            label = "রাগ / Angry",
            keywords = listOf("angry", "mad", "rag", "রাগ", "গুসসা"),
            emojis = codePointList("😤 😡 😠 🤬 👿 💢 💥"),
        ),
        EmojiSearchGroup(
            label = "হাত / Hand",
            keywords = listOf("hand", "ok", "clap", "pray", "hat", "হাত", "দোয়া", "নমস্কার", "সালাম"),
            emojis = codePointList("👍 👎 🙏 👏 🤝 ✌️ 🤞 🫰 🤟 👌 🤌 👋 🙌 🫶 🤲 💪 ✍️ ☝️ 👉 👈 👇"),
        ),
        EmojiSearchGroup(
            label = "বাংলাদেশ ও ইসলাম / BD",
            keywords = listOf("bangladesh", "bd", "flag", "islam", "eid", "mosque", "বাংলাদেশ", "ঈদ", "মসজিদ", "পতাকা"),
            emojis = codePointList("🇧🇩 🇵🇸 🇸🇦 🕌 🕋 🌙 ⭐ 🌟 ✨ 🤲 ❤️‍🔥 💐 🌹 🌸 🪷 🍛 🍚 🫖 🇧🇩"),
        ),
        EmojiSearchGroup(
            label = "খাবার / Food",
            keywords = listOf("food", "eat", "cake", "tea", "coffee", "khabar", "খাবার", "চা", "কেক", "বিরিয়ানি"),
            emojis = codePointList("🍚 🍛 🍜 🍲 🍗 🥩 🍔 🍕 🍟 🥪 🌮 🍳 🍰 🎂 🧁 🍦 🍫 ☕ 🫖 🍵 🧃 🥭 🍎 🍉 🍌"),
        ),
        EmojiSearchGroup(
            label = "আগুন ও উৎসব / Fire",
            keywords = listOf("fire", "party", "gift", "star", "celebrate", "agun", "আগুন", "উৎসব", "উপহার"),
            emojis = codePointList("🔥 💯 ✨ ⭐ 🌟 ⚡ 💥 🎉 🎊 🎈 🎁 🏆 🥇 👑 💎 🎆 🎇 🥳"),
        ),
        EmojiSearchGroup(
            label = "ফুল ও প্রকৃতি / Flower",
            keywords = listOf("flower", "nature", "tree", "sun", "moon", "rain", "ful", "ফুল", "বৃষ্টি", "চাঁদ"),
            emojis = codePointList("🌹 🥀 🌺 🌻 🌼 🌷 🌸 🪷 💐 🌿 🍀 🌴 ☀️ 🌙 ⭐ 🌈 🌧️ ⛈️ ❄️ 🌊"),
        ),
        EmojiSearchGroup(
            label = "প্রাণী / Animal",
            keywords = listOf("animal", "cat", "dog", "bird", "lion", "tiger", "prani", "বিড়াল", "বাঘ", "পাখি"),
            emojis = codePointList("🐱 🐈 🦁 🐯 🐶 🐕 🐺 🦊 🐼 🐨 🐰 🐮 🐴 🦄 🐘 🐒 🦅 🕊️ 🦋 🐝 🐢 🐬 🦈"),
        ),
    )

    fun search(query: String): List<String> {
        val cleaned = query.trim().lowercase()
        if (cleaned.isEmpty()) return emptyList()
        val matched = LinkedHashSet<String>()
        searchGroups.forEach { group ->
            if (group.keywords.any { it.contains(cleaned) || cleaned.contains(it) } ||
                group.label.lowercase().contains(cleaned)
            ) {
                matched.addAll(group.emojis)
            }
        }
        return matched.toList()
    }
}
