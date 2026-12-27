package pcshop.business.pcbuilder;

import jakarta.persistence.*;

@Entity
@Table(name = "pc_builds")
public class PCBuild {

    @Id
    @Column(name = "build_id", length = 30)
    private String buildId;

    @Column(name = "psu_brand", length = 50)
    private String psuBrand;

    @Column(name = "cabinet_brand", length = 50)
    private String cabinetBrand;

    @Column(name = "ram_brand", length = 50)
    private String ramBrand;

    @Column(name = "cabinet_type", length = 50)
    private String cabinetType;

    @Column(name = "cpu_cores")
    private int cpuCores;

    @Column(name = "cpu_threads")
    private int cpuThreads;

    @Column(name = "psu_wattage")
    private int psuWattage;

    @Column(name = "motherboard_chipset", length = 50)
    private String motherboardChipset;

    @Column(name = "storage_capacity_gb")
    private int storageCapacityGb;

    @Column(name = "ram_speed_mhz")
    private int ramSpeedMhz;

    @Column(name = "gpu_brand", length = 50)
    private String gpuBrand;

    @Column(name = "storage_type", length = 50)
    private String storageType;

    @Column(name = "ram_type", length = 20)
    private String ramType;

    @Column(name = "cooler_brand", length = 50)
    private String coolerBrand;

    @Column(name = "motherboard_model", length = 100)
    private String motherboardModel;

    @Column(name = "cooler_type", length = 50)
    private String coolerType;

    @Column(name = "cpu_brand", length = 50)
    private String cpuBrand;

    @Column(name = "motherboard_brand", length = 50)
    private String motherboardBrand;

    @Column(name = "ram_size_gb")
    private int ramSizeGb;

    @Column(name = "gpu_model", length = 100)
    private String gpuModel;

    @Column(name = "cpu_model", length = 100)
    private String cpuModel;

    @Column(name = "component_price_cpu")
    private int componentPriceCpu;

    @Column(name = "component_price_motherboard")
    private int componentPriceMotherboard;

    @Column(name = "component_price_ram")
    private int componentPriceRam;

    @Column(name = "component_price_gpu")
    private int componentPriceGpu;

    @Column(name = "component_price_cooler")
    private int componentPriceCooler;

    @Column(name = "component_price_cabinet")
    private int componentPriceCabinet;

    @Column(name = "component_price_psu")
    private int componentPricePsu;

    @Column(name = "component_price_storage")
    private int componentPriceStorage;

    @Column(name = "assembly_fee")
    private int assemblyFee;

    @Column(name = "build_price_inr")
    private int buildPriceInr;

    public PCBuild() {}

    // Bạn dùng IDE (Alt + Insert) generate đầy đủ Getter & Setter cho tất cả các field trên
}