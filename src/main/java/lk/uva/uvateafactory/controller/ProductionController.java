package lk.uva.uvateafactory.controller;


import lk.uva.uvateafactory.dao.ProductionDao;

import lk.uva.uvateafactory.entity.Production;
import lk.uva.uvateafactory.entity.Productionproduct;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@CrossOrigin
@RestController
@RequestMapping(value = "/productions")
public class ProductionController {

    @Autowired
    private ProductionDao productionDao;

    @GetMapping(produces = "application/json")
    public List<Production> get(@RequestParam HashMap<String,String> params) {

        String date = params.get("date");
        String areaid = params.get("areaid");
        String teamakerid = params.get("teamakerid");
        String productid = params.get("productid");

        List<Production> productions = this.productionDao.findAll();

        if(params.isEmpty()) return productions;

        Stream<Production> productionstrm = productions.stream();

        if(date!=null) productionstrm = productionstrm.filter(e -> e. getDate().toString().equals(date));
        if(areaid!=null) productionstrm = productionstrm.filter(e -> e. getProductionorder().getArea().getId()==Integer.parseInt(areaid));
        if(teamakerid!=null) productionstrm = productionstrm.filter(e -> e. getProductionorder().getTeamaker().getId()==Integer.parseInt(teamakerid));
        if(productid!=null) productionstrm = productionstrm.filter(e -> e. getProductionproducts().stream().anyMatch(produproduct-> produproduct.getProduct().getId()==Integer.parseInt(productid)));


        return productionstrm.collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HashMap<String, String> add(@RequestBody Production production) {

        HashMap<String, String> response = new HashMap<>();
        String errors = "";

        for (Productionproduct proproduct : production.getProductionproducts()) proproduct.setProduction(production);

        productionDao.save(production);

        response.put("id", String.valueOf(production.getId()));
        response.put("url", "/productions/" + production.getId());
        response.put("errors", errors);

        return response;

    }


    @PutMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HashMap<String, String> update(@RequestBody Production production) {

        HashMap<String, String> response = new HashMap<>();
        String errors = "";


        Production extProduction = productionDao.findByMyId(production.getId());


        if (extProduction != null) {

            try {
                extProduction.getProductionproducts().clear();
                production.getProductionproducts().forEach(producproduct -> {
                    producproduct.setProduction(extProduction);
                    extProduction.getProductionproducts().add(producproduct);
                    producproduct.setProduction(extProduction);
                });

                BeanUtils.copyProperties(production, extProduction, "id","productionproducts");

                productionDao.save(extProduction); // Save the updated extProduction object

                response.put("id", String.valueOf(production.getId()));
                response.put("url", "/productions/" + production.getId());
                response.put("errors", errors);


            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return response;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public HashMap<String,String> delete(@PathVariable Integer id) {

        HashMap<String,String> responce = new HashMap<>();
        String errors="";

        Production production = productionDao.findByMyId(id);

        if(production==null)
            errors = errors+"<br> Production Does Not Existed.";

        if(errors=="") productionDao.delete(production);
        else errors = "Server Validation Errors : <br>"+errors;

        responce.put("id",String.valueOf(id));
        responce.put("url","/productions/"+id);
        responce.put("errors",errors);

        return responce;

    }

}
