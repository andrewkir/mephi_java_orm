package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.ModuleInput;
import ru.andrewkir.api.CatalogDtos.ModuleView;
import ru.andrewkir.entity.Module;
import ru.andrewkir.service.ModuleService;

@RestController
@RequestMapping("/api/modules")
public class ModuleController extends CrudController<Module, ModuleInput, ModuleView> {
    public ModuleController(ModuleService service) {
        super(service, ModuleView::id);
    }
}
