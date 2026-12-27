package pcshop.business.pcbuilder;

import jakarta.persistence.*;

@Entity
@Table(name = "pc_builds")
public class PCBuild {

    @Id
    @Column(name = "build_id", length = 50)
    private String buildId;

    @Column(name = "use_case", length = 100)
    private String useCase;

    @Column(name = "build_price_vnd")
    private long buildPriceVnd;

    @Column(name = "assembly_fee")
    private long assemblyFee;

    @Column(name = "cpu_brand")
    private String cpuBrand;

    @Column(name = "cpu_model")
    private String cpuModel;

    @Column(name = "cpu_cores")
    private int cpuCores;

    @Column(name = "cpu_threads")
    private int cpuThreads;

    @Column(name = "gpu_brand")
    private String gpuBrand;

    @Column(name = "gpu_model")
    private String gpuModel;

    @Column(name = "motherboard_brand")
    private String motherboardBrand;

    @Column(name = "motherboard_chipset")
    private String motherboardChipset;

    @Column(name = "motherboard_model")
    private String motherboardModel;

    @Column(name = "ram_brand")
    private String ramBrand;

    @Column(name = "ram_type")
    private String ramType;

    @Column(name = "ram_size_gb")
    private int ramSizeGb;

    @Column(name = "ram_speed_mhz")
    private int ramSpeedMhz;

    @Column(name = "storage_type")
    private String storageType;

    @Column(name = "storage_capacity_gb")
    private int storageCapacityGb;

    @Column(name = "psu_brand")
    private String psuBrand;

    @Column(name = "psu_wattage")
    private int psuWattage;

    @Column(name = "cooler_brand")
    private String coolerBrand;

    @Column(name = "cooler_type")
    private String coolerType;

    @Column(name = "cabinet_brand")
    private String cabinetBrand;

    @Column(name = "cabinet_type")
    private String cabinetType;

    @Column(name = "component_price_cpu")
    private long componentPriceCpu;

    @Column(name = "component_price_motherboard")
    private long componentPriceMotherboard;

    @Column(name = "component_price_ram")
    private long componentPriceRam;

    @Column(name = "component_price_gpu")
    private long componentPriceGpu;

    @Column(name = "component_price_cooler")
    private long componentPriceCooler;

    @Column(name = "component_price_cabinet")
    private long componentPriceCabinet;

    @Column(name = "component_price_psu")
    private long componentPricePsu;

    @Column(name = "component_price_storage")
    private long componentPriceStorage;

    public PCBuild() {}

    // Getters
    public String getBuildId() { return buildId; }
    public String getUseCase() { return useCase; }
    public long getBuildPriceVnd() { return buildPriceVnd; }
    public long getAssemblyFeeVnd() { return Math.round((assemblyFee * 300.0) / 10000.0) * 10000L; }
    public String getCpuBrand() { return cpuBrand; }
    public String getCpuModel() { return cpuModel; }
    public int getCpuCores() { return cpuCores; }
    public int getCpuThreads() { return cpuThreads; }
    public String getGpuBrand() { return gpuBrand; }
    public String getGpuModel() { return gpuModel; }
    public String getMotherboardBrand() { return motherboardBrand; }
    public String getMotherboardChipset() { return motherboardChipset; }
    public String getMotherboardModel() { return motherboardModel; }
    public String getRamBrand() { return ramBrand; }
    public String getRamType() { return ramType; }
    public int getRamSizeGb() { return ramSizeGb; }
    public int getRamSpeedMhz() { return ramSpeedMhz; }
    public String getStorageType() { return storageType; }
    public int getStorageCapacityGb() { return storageCapacityGb; }
    public String getPsuBrand() { return psuBrand; }
    public int getPsuWattage() { return psuWattage; }
    public String getCoolerBrand() { return coolerBrand; }
    public String getCoolerType() { return coolerType; }
    public String getCabinetBrand() { return cabinetBrand; }
    public String getCabinetType() { return cabinetType; }
}