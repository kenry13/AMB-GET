package com.ambget.app.data.local

import androidx.room.withTransaction
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.CompatibilityEntity
import com.ambget.app.data.local.entity.ProductCompatibilityEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.entity.ProductImageEntity
import com.ambget.app.data.local.entity.ProductSpecEntity
import com.ambget.app.data.local.enums.CompatibilityType

object DatabaseSeeder {

    suspend fun seedIfEmpty(database: AmbGetDatabase) {
        database.withTransaction {
            val productDao = database.productDao()
            if (productDao.getCategoryCount() > 0) {
                return@withTransaction
            }

            // 1. Categories (ID 1-7)
            val categories = listOf(
                CategoryEntity(id = 1, name = "Charger & Adaptor", iconName = "ic_charger"),
                CategoryEntity(id = 2, name = "Kabel Data", iconName = "ic_kabel"),
                CategoryEntity(id = 3, name = "Earphone & Headset", iconName = "ic_earphone"),
                CategoryEntity(id = 4, name = "Tempered Glass", iconName = "ic_tempered_glass"),
                CategoryEntity(id = 5, name = "Casing", iconName = "ic_casing"),
                CategoryEntity(id = 6, name = "Power Bank", iconName = "ic_powerbank"),
                CategoryEntity(id = 7, name = "Holder HP", iconName = "ic_holder"),
            )
            productDao.insertCategories(categories)

            // 2. Compatibilities (CONNECTOR & DEVICE)
            val compatibilities = listOf(
                // CONNECTOR
                CompatibilityEntity(id = 1, name = "USB Type-C", type = CompatibilityType.CONNECTOR),
                CompatibilityEntity(id = 2, name = "Lightning", type = CompatibilityType.CONNECTOR),
                CompatibilityEntity(id = 3, name = "Micro USB", type = CompatibilityType.CONNECTOR),
                CompatibilityEntity(id = 4, name = "Wireless / MagSafe", type = CompatibilityType.CONNECTOR),

                // DEVICE
                CompatibilityEntity(id = 5, name = "iPhone 13 / 14", type = CompatibilityType.DEVICE),
                CompatibilityEntity(id = 6, name = "iPhone 15 / 16 Series", type = CompatibilityType.DEVICE),
                CompatibilityEntity(id = 7, name = "Samsung Galaxy S23 / S24", type = CompatibilityType.DEVICE),
                CompatibilityEntity(id = 8, name = "Samsung Galaxy A Series", type = CompatibilityType.DEVICE),
                CompatibilityEntity(id = 9, name = "Xiaomi / Redmi / POCO", type = CompatibilityType.DEVICE),
                CompatibilityEntity(id = 10, name = "Universal / Semua HP", type = CompatibilityType.DEVICE)
            )
            productDao.insertCompatibilities(compatibilities)

            // 3. Products (24 products total)
            val now = System.currentTimeMillis()

            data class ProductSeedData(
                val id: Long,
                val categoryId: Long,
                val name: String,
                val brand: String,
                val description: String,
                val price: Long,
                val stock: Int,
                val isRecommended: Boolean,
                val assetName: String,
                val specs: List<Pair<String, String>>,
                val compatibilityIds: List<Long>
            )

            val seedProducts = listOf(
                // Category 5: Casing (Products 1..4) -> categoryId = 5
                ProductSeedData(
                    id = 1,
                    categoryId = 5,
                    name = "Case Silicone Premium iPhone 15",
                    brand = "Spigen",
                    description = "Case silikon lembut dengan pelindung kamera ekstra dan lapisan microfiber halus di bagian dalam.",
                    price = 149000L,
                    stock = 25,
                    isRecommended = true,
                    assetName = "produk_casing",
                    specs = listOf("Bahan" to "Silikon TPU & Microfiber", "Warna" to "Hitam", "Garansi" to "6 Bulan"),
                    compatibilityIds = listOf(1, 6)
                ),
                ProductSeedData(
                    id = 2,
                    categoryId = 5,
                    name = "Clear Case Anti-Drop Galaxy S24",
                    brand = "Ringke",
                    description = "Casing transparan dengan perlindungan sudut bermaterial TPU lentur dan PC keras anti gores.",
                    price = 129000L,
                    stock = 15,
                    isRecommended = false,
                    assetName = "produk_casing",
                    specs = listOf("Bahan" to "Polikarbonat & TPU", "Fitur" to "Anti-Yellowing", "Ketahanan" to "Drop Protection"),
                    compatibilityIds = listOf(1, 7)
                ),
                ProductSeedData(
                    id = 3,
                    categoryId = 5,
                    name = "Magnetic Armor MagSafe Case",
                    brand = "ESR",
                    description = "Case MagSafe tahan banting dengan ring magnetik kuat N52M untuk pengisian daya nirkabel.",
                    price = 189000L,
                    stock = 0,
                    isRecommended = true,
                    assetName = "produk_casing",
                    specs = listOf("Bahan" to "Akrilik & Bumper TPU", "Fitur" to "MagSafe Compatible", "Warna" to "Transparan"),
                    compatibilityIds = listOf(4, 5, 6)
                ),
                ProductSeedData(
                    id = 4,
                    categoryId = 5,
                    name = "Shockproof Matte Case Redmi Note 13",
                    brand = "Nillkin",
                    description = "Casing dengan permukaan matte presisi tinggi yang nyaman digenggam dan bebas sidik jari.",
                    price = 79000L,
                    stock = 30,
                    isRecommended = false,
                    assetName = "produk_casing",
                    specs = listOf("Bahan" to "Hard PC Matte", "Fitur" to "Anti Sidik Jari", "Warna" to "Navy Blue"),
                    compatibilityIds = listOf(1, 9)
                ),

                // Category 1: Charger & Adaptor (Products 5..8) -> categoryId = 1
                ProductSeedData(
                    id = 5,
                    categoryId = 1,
                    name = "GaN Charger Fast Charging 65W Dual Port",
                    brand = "Anker",
                    description = "Adaptor charger ringkas teknologi GaN3 dengan port USB-C PD dan USB-A PowerIQ 3.0.",
                    price = 349000L,
                    stock = 20,
                    isRecommended = true,
                    assetName = "produk_charger",
                    specs = listOf("Output Maks" to "65W", "Port" to "1x USB-C + 1x USB-A", "Teknologi" to "GaN III"),
                    compatibilityIds = listOf(1, 2, 10)
                ),
                ProductSeedData(
                    id = 6,
                    categoryId = 1,
                    name = "Adaptor Charge 20W PD Type-C",
                    brand = "Aukey",
                    description = "Kepala charger Power Delivery 20W ultra kecil khusus pengisian cepat smartphone iOS & Android.",
                    price = 139000L,
                    stock = 40,
                    isRecommended = false,
                    assetName = "produk_charger",
                    specs = listOf("Output Maks" to "20W PD", "Port" to "USB-C", "Ukuran" to "Mini Cube"),
                    compatibilityIds = listOf(1, 2, 10)
                ),
                ProductSeedData(
                    id = 7,
                    categoryId = 1,
                    name = "MagSafe Wireless Charger 15W",
                    brand = "Baseus",
                    description = "Pad pengisi daya nirkabel magnetik 15W ultra tipis dengan kabel Type-C terintegrasi.",
                    price = 199000L,
                    stock = 12,
                    isRecommended = true,
                    assetName = "produk_charger",
                    specs = listOf("Daya Wireless" to "15W Max", "Material" to "Aluminium Alloy", "Panjang Kabel" to "1.2 Meter"),
                    compatibilityIds = listOf(4, 5, 6)
                ),
                ProductSeedData(
                    id = 8,
                    categoryId = 1,
                    name = "Fast Charger 25W Super Fast Charging",
                    brand = "Samsung",
                    description = "Adaptor resmi pengisian super cepat 25W Type-C Power Delivery 3.0 PPS.",
                    price = 229000L,
                    stock = 18,
                    isRecommended = false,
                    assetName = "produk_charger",
                    specs = listOf("Output Maks" to "25W PPS", "Port" to "USB-C", "Garansi" to "1 Tahun"),
                    compatibilityIds = listOf(1, 7, 8)
                ),

                // Category 3: Earphone & Headset (Products 9..12) -> categoryId = 3
                ProductSeedData(
                    id = 9,
                    categoryId = 3,
                    name = "TWS Bluetooth 5.3 Noise Cancelling",
                    brand = "Anker Soundcore",
                    description = "Earphone nirkabel Bluetooth 5.3 dengan driver 10mm, ENC mic jernih, dan baterai hingga 28 jam.",
                    price = 299000L,
                    stock = 50,
                    isRecommended = true,
                    assetName = "produk_earphone",
                    specs = listOf("Bluetooth" to "V5.3", "Ketahanan Baterai" to "28 Jam total", "Fitur" to "IPX5 Water Resistant"),
                    compatibilityIds = listOf(10)
                ),
                ProductSeedData(
                    id = 10,
                    categoryId = 3,
                    name = "Earphone Type-C Hi-Res Audio",
                    brand = "Baseus",
                    description = "Earphone kabel konektor Type-C dengan DAC chip 24bit/96kHz untuk suara audiophile jernih.",
                    price = 89000L,
                    stock = 35,
                    isRecommended = false,
                    assetName = "produk_earphone",
                    specs = listOf("Konektor" to "USB Type-C", "Chip" to "DAC Hi-Res", "Panjang Kabel" to "1.1 Meter"),
                    compatibilityIds = listOf(1, 10)
                ),
                ProductSeedData(
                    id = 11,
                    categoryId = 3,
                    name = "Earphone Lightning Stereo Bass",
                    brand = "Vivan",
                    description = "Earphone kabel konektor Lightning terverifikasi MFi dengan mikrofon bawaan dan kontrol volume.",
                    price = 119000L,
                    stock = 22,
                    isRecommended = false,
                    assetName = "produk_earphone",
                    specs = listOf("Konektor" to "Lightning MFi", "Driver" to "14mm Dynamic", "Fitur" to "In-line Control"),
                    compatibilityIds = listOf(2, 5)
                ),
                ProductSeedData(
                    id = 12,
                    categoryId = 3,
                    name = "Wireless Gaming Earbuds Low Latency",
                    brand = "REMAX",
                    description = "Earbuds gaming bebas lag dengan latensi ultra rendah 40ms dan efek lampu LED RGB.",
                    price = 219000L,
                    stock = 14,
                    isRecommended = true,
                    assetName = "produk_earphone",
                    specs = listOf("Latensi" to "40ms Game Mode", "Driver" to "13mm Composite", "Desain" to "Cyberpunk RGB"),
                    compatibilityIds = listOf(10)
                ),

                // Category 7: Holder HP (Products 13..15) -> categoryId = 7
                ProductSeedData(
                    id = 13,
                    categoryId = 7,
                    name = "Holder HP Mobil Magnetic Air Vent",
                    brand = "Baseus",
                    description = "Holder smartphone mobil dipasang pada ventilasi AC dengan 6 magnet Neodymium N52 sangat kokoh.",
                    price = 69000L,
                    stock = 60,
                    isRecommended = false,
                    assetName = "produk_holder",
                    specs = listOf("Tipe Mount" to "Air Vent AC", "Magnet" to "6x N52 Neodymium", "Rotasi" to "360 Derajat"),
                    compatibilityIds = listOf(10)
                ),
                ProductSeedData(
                    id = 14,
                    categoryId = 7,
                    name = "Stand HP Meja Alumunium Foldable",
                    brand = "UGREEN",
                    description = "Dudukan ponsel & tablet meja berbahan aluminium padat yang bisa dilipat dan diatur sudut pandangnya.",
                    price = 99000L,
                    stock = 45,
                    isRecommended = true,
                    assetName = "produk_holder",
                    specs = listOf("Bahan" to "Full Aluminium Alloy", "Sudut Kemiringan" to "0-100 Derajat", "Beban Maks" to "1 KG"),
                    compatibilityIds = listOf(10)
                ),
                ProductSeedData(
                    id = 15,
                    categoryId = 7,
                    name = "Holder Motor Waterproof Stang",
                    brand = "GUB",
                    description = "Holder smartphone sepeda motor tahan air hujan IPX6 dengan layar sentuh mika TPU sensitif.",
                    price = 115000L,
                    stock = 19,
                    isRecommended = false,
                    assetName = "produk_holder",
                    specs = listOf("Proteksi" to "Waterproof IPX6", "Bahan" to "ABS & Karet Silikon", "Ukuran HP" to "4.7 - 6.8 Inch"),
                    compatibilityIds = listOf(10)
                ),

                // Category 2: Kabel Data (Products 16..18) -> categoryId = 2
                ProductSeedData(
                    id = 16,
                    categoryId = 2,
                    name = "Kabel Data Braided Type-C to Type-C 100W",
                    brand = "UGREEN",
                    description = "Kabel nilon jalinan kuat tahan tekukan support Power Delivery 100W/5A dan kecepatan data 480Mbps.",
                    price = 75000L,
                    stock = 70,
                    isRecommended = true,
                    assetName = "produk_kabel_data",
                    specs = listOf("Daya Maks" to "100W (20V/5A)", "Bahan" to "Nylon Braided", "Panjang" to "1 Meter"),
                    compatibilityIds = listOf(1, 10)
                ),
                ProductSeedData(
                    id = 17,
                    categoryId = 2,
                    name = "Kabel Data Type-C to Lightning Fast Charge",
                    brand = "Anker",
                    description = "Kabel pengisian cepat bersertifikasi MFi untuk iPhone dengan daya tahan lebih dari 12.000 kali tekukan.",
                    price = 129000L,
                    stock = 30,
                    isRecommended = false,
                    assetName = "produk_kabel_data",
                    specs = listOf("Sertifikasi" to "Apple MFi", "Panjang" to "0.9 Meter", "Kecepatan Data" to "480Mbps"),
                    compatibilityIds = listOf(1, 2, 5)
                ),
                ProductSeedData(
                    id = 18,
                    categoryId = 2,
                    name = "Kabel Data 3 in 1 Multi Charger",
                    brand = "Baseus",
                    description = "Kabel 3 cabang (Type-C, Lightning, Micro USB) untuk mengisi daya 3 perangkat sekaligus secara efisien.",
                    price = 65000L,
                    stock = 40,
                    isRecommended = false,
                    assetName = "produk_kabel_data",
                    specs = listOf("Konektor Output" to "Type-C, Lightning, Micro USB", "Arus Maks" to "3.5A Total", "Panjang" to "1.2 Meter"),
                    compatibilityIds = listOf(1, 2, 3, 10)
                ),

                // Category 6: Power Bank (Products 19..21) -> categoryId = 6
                ProductSeedData(
                    id = 19,
                    categoryId = 6,
                    name = "Powerbank 10000mAh Fast Charging 22.5W",
                    brand = "Aukey",
                    description = "Powerbank slim 10000mAh dengan tampilan indikator angka LED digital dan fitur pengisian cepat QC3.0/PD.",
                    price = 249000L,
                    stock = 25,
                    isRecommended = true,
                    assetName = "produk_power_bank",
                    specs = listOf("Kapasitas" to "10000mAh / 37Wh", "Output Maks" to "22.5W QC/PD", "Berat" to "210 Gram"),
                    compatibilityIds = listOf(1, 2, 10)
                ),
                ProductSeedData(
                    id = 20,
                    categoryId = 6,
                    name = "Powerbank Magnetic Wireless 5000mAh",
                    brand = "Baseus",
                    description = "Powerbank nirkabel magnetik MagSafe super ringkas 5000mAh yang mudah ditempelkan di belakang ponsel.",
                    price = 289000L,
                    stock = 16,
                    isRecommended = false,
                    assetName = "produk_power_bank",
                    specs = listOf("Kapasitas" to "5000mAh", "Daya Wireless" to "20W Wired / 15W Wireless", "Fitur" to "Pass-through Charging"),
                    compatibilityIds = listOf(4, 5, 6)
                ),
                ProductSeedData(
                    id = 21,
                    categoryId = 6,
                    name = "Powerbank 20000mAh High Capacity 20W",
                    brand = "Vivan",
                    description = "Powerbank kapasitas raksasa 20000mAh cocok untuk perjalanan jauh dengan 3 port output bersamaan.",
                    price = 319000L,
                    stock = 10,
                    isRecommended = true,
                    assetName = "produk_power_bank",
                    specs = listOf("Kapasitas" to "20000mAh", "Port" to "2x USB-A + 1x USB-C", "Output" to "20W Power Delivery"),
                    compatibilityIds = listOf(1, 2, 3, 10)
                ),

                // Category 4: Tempered Glass (Products 22..24) -> categoryId = 4
                ProductSeedData(
                    id = 22,
                    categoryId = 4,
                    name = "Tempered Glass Full Cover 9H iPhone 15",
                    brand = "Spigen AlignMaster",
                    description = "Pelindung layar kaca tempered kekerasan 9H dilapisi oleophobic anti minyak lengkap dengan tray pemasangan.",
                    price = 119000L,
                    stock = 35,
                    isRecommended = false,
                    assetName = "produk_tempered_glass",
                    specs = listOf("Kekerasan" to "9H Hardness", "Lapisan" to "Oleophobic Anti-Fingerprint", "Kemasan" to "Isi 2 Pcs"),
                    compatibilityIds = listOf(1, 6)
                ),
                ProductSeedData(
                    id = 23,
                    categoryId = 4,
                    name = "Tempered Glass Privacy Anti-Spy Galaxy S24",
                    brand = "Nillkin",
                    description = "Kaca pelindung anti intip (privacy screen filter) menjaga layar tetap terlihat jelas dari depan tetapi gelap dari samping.",
                    price = 99000L,
                    stock = 28,
                    isRecommended = true,
                    assetName = "produk_tempered_glass",
                    specs = listOf("Tipe" to "Privacy Filter 28 Derajat", "Kekerasan" to "9H Tempered Glass", "Fitur" to "Case Friendly"),
                    compatibilityIds = listOf(1, 7)
                ),
                ProductSeedData(
                    id = 24,
                    categoryId = 4,
                    name = "Hydrogel Screen Protector Full Curved",
                    brand = "Ringke",
                    description = "Pelindung layar hydrogel fleksibel bening yang melapisi hingga lengkungan tepi layar dengan kemampuan self-healing.",
                    price = 49000L,
                    stock = 50,
                    isRecommended = false,
                    assetName = "produk_tempered_glass",
                    specs = listOf("Material" to "TPU Hydrogel Film", "Fitur" to "Self-Healing Goresan", "Ketebalan" to "0.15mm Ultra Thin"),
                    compatibilityIds = listOf(1, 8, 9, 10)
                )
            )

            for ((index, p) in seedProducts.withIndex()) {
                val productCreatedAt = now - ((seedProducts.size - index) * 3_600_000L)

                val productEntity = ProductEntity(
                    id = p.id,
                    categoryId = p.categoryId,
                    name = p.name,
                    brand = p.brand,
                    description = p.description,
                    price = p.price,
                    stock = p.stock,
                    createdAt = productCreatedAt,
                    isRecommended = p.isRecommended
                )
                productDao.insertProduct(productEntity)

                val imageEntity = ProductImageEntity(
                    productId = p.id,
                    assetName = p.assetName,
                    sortOrder = 1
                )
                productDao.insertProductImages(listOf(imageEntity))

                val specEntities = p.specs.map { (label, value) ->
                    ProductSpecEntity(
                        productId = p.id,
                        label = label,
                        value = value
                    )
                }
                productDao.insertProductSpecs(specEntities)

                val compEntities = p.compatibilityIds.map { compId ->
                    ProductCompatibilityEntity(
                        productId = p.id,
                        compatibilityId = compId
                    )
                }
                productDao.insertProductCompatibilities(compEntities)
            }
        }
    }
}
