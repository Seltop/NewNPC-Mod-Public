package com.nyfaria.newnpcmod.api;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum CapeEnum implements StringRepresentable {
    MIGRATOR("migrator", "https://laby.net/texture/download/5b37a01fde6a3e075f3bc5694c18e667.png"),
    MINECON("vanilla", "https://laby.net/texture/download/21c9cf811d476ae1c4e58f3cceace025.png"),
    CHERRY_BLOSSOM("cherry_blossom", "https://laby.net/texture/download/b4acb3ba0ca9d89e996928e21fad42c5.png"),
    MINECON_2016("minecon_2016", "https://laby.net/texture/download/de4a8ad0267f4fc0f41a732ebcf10ec9.png"),
    MINECON_2015("minecon_2015", "https://media.discordapp.net/attachments/977009237861498990/1227653777264218133/cape_4d1709d6e62c99ec7220e0787df0362e.png?ex=662930ad&is=6616bbad&hm=532f4304240988f718784a0db476558fa15f636c40794d2a87e4f09c0d40762f&=&format=webp&quality=lossless&width=70&height=35"),
    MINECON_2013("minecon_2013", "https://laby.net/texture/download/37cd76a8a0879233398d127099326cb7.png"),
    MINECON_2012("minecon_2012", "https://laby.net/texture/download/2b7ccdbfd1d89520f335822140d83d52.png"),
    MINECON_2011("minecon_2011", "https://laby.net/texture/download/00f15c80c9ab3540477210d4e58af337.png"),
    REALMS_MAPMAKER("realms_mapmaker", "https://media.discordapp.net/attachments/977009237861498990/1227654156227973202/cape_492d8392bf27b659897752dca6de7778.png?ex=66293107&is=6616bc07&hm=040c3fc5af86e3ced98b02adfbf710d8965e7314d3a2e1a55ba5bba5710d8f9a&=&format=webp&quality=lossless&width=70&height=35"),
    MOJANG("mojang", "https://laby.net/texture/download/6390c54ca1e541a75235dadf23555ed2.png"),
    MOJANG_STUDIOS("mojang_studios", "https://laby.net/texture/download/8fb7780634ea6c0729fea7a7e6f50c28.png"),
    TRANSLATOR("translator", "https://media.discordapp.net/attachments/977009237861498990/1227654516623802389/cape_a944bd437bb6d12822f740c55ee1a3c9.png?ex=6629315d&is=6616bc5d&hm=a9405f13ca15f72b4f901fe6445e30bae04b65962149321c76bd412b37cc28c8&=&format=webp&quality=lossless&width=70&height=35"),
    MOJIRA_MODERATOR("mojira_moderator", "https://laby.net/texture/download/172e4e9fd6c0afdf086b8bdb58c0bad5.png"),
    MOJANG_CLASIC("mojang_clasic", "https://laby.net/texture/download/7c07865bdc148efb0d1eb95829eaf11a.png"),
    COBALT("cobalt", "https://laby.net/texture/download/bd64503808bc49c8d80e327754894d4f.png"),
    SCROLLS("scrolls", "https://media.discordapp.net/attachments/977009237861498990/1227655042765422634/cape_1044b1f5dfc2626b573d8d74a9307a7f.png?ex=662931da&is=6616bcda&hm=837fb15fc46f0da7a9ecaf07afcd6329cb852e707db1b0186cf210636a22f1c5&=&format=webp&quality=lossless&width=70&height=35"),
    TRANSLATOR_CHINESE("translator_chinese", "https://raw.githubusercontent.com/Nyfaria/resourcestorage/main/cape_a2b113cab4c553b9b306f25e2d599513.png"),
    VALENTINE("valentine", "https://laby.net/texture/download/bfa8cc9d7af57fd856890af7c2bf2a4a.png"),
    TURTLE("turtle", "https://laby.net/texture/download/22923c6efb6deee96bd7ecd87086bbb8.png"),
    BIRTHDAY("birthday", "https://media.discordapp.net/attachments/977009237861498990/1227658162614702141/cape_04ddcbd316ec68364238697174fb1c61.png?ex=662934c2&is=6616bfc2&hm=44e8b4143f2ef95fe675a22fe8c5629add79671fc93fa6eb2403566558a7ca6b&=&format=webp&quality=lossless&width=70&height=35"),
    TRANSLATOR_JAPANESE("translator_japanese", "https://laby.net/texture/download/008daa52d7b3e61b686f7cafa3680c0f.png"),
    SPADE("spade", "https://laby.net/texture/download/f0b8db3ae2d2857c6d262fcbc2aa4737.png"),
    SNOWMAN("snowman", "https://media.discordapp.net/attachments/977009237861498990/1227658441477328916/cape_6206c2b3261ba9b033aae57e32121a86.png?ex=66293505&is=6616c005&hm=02554df01f6f94d3ef6a2bb2c0263622dd25e29dee7483c67b5d1009bc35b0d0&=&format=webp&quality=lossless&width=70&height=35"),
    MILLIONTH_CUSTOMER("millionth_customer", "https://laby.net/texture/download/47d30b5dd95e65e696fc9ff186d8ee33.png"),
    DB("db", "https://raw.githubusercontent.com/Nyfaria/resourcestorage/main/cape_e71149cdca1d763faf5d4549edc0620b.png"),
    PRISMARINE("prismarine", "https://media.discordapp.net/attachments/977009237861498990/1227658716195852338/cape_b32d8c1671c2936e81ec7e711e2af8e4.png?ex=66293546&is=6616c046&hm=febdec13afc718d5abc18307122f5ce1a403909ff671719ecb9b8bd5a59446ab&=&format=webp&quality=lossless&width=70&height=35");

    private static final EnumCodec<CapeEnum> CODEC = StringRepresentable.fromEnum(CapeEnum::values);
    private final String name;
    private final String url;
    CapeEnum(String name, String url) {
        this.name = name;
        this.url = url;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public String getUrl() {
        return url;
    }
    public static Codec<CapeEnum> codec() {
        return CODEC;
    }
    public static CapeEnum byName(String name) {
        return CODEC.byName(name);
    }
}
