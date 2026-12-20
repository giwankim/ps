package leetcode.p0801_0900

/** [819. Most Common Word](https://leetcode.com/problems/most-common-word/) */
class MostCommonWord {
    fun mostCommonWord(
        paragraph: String,
        banned: Array<String>,
    ): String {
        val counts: MutableMap<String, Int> = mutableMapOf()
        val words =
            paragraph
                .replace("\\W+".toRegex(), " ")
                .trim()
                .lowercase()
                .split(" ")
        for (word in words) {
            if (!banned.contains(word)) {
                counts[word] = counts.getOrDefault(word, defaultValue = 0) + 1
            }
        }
        return counts.maxByOrNull { it.value }?.key ?: ""
    }
}
