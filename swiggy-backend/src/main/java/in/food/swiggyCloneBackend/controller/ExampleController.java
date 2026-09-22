package in.food.swiggyCloneBackend.controller;


import in.food.swiggyCloneBackend.entity.Example;
import in.food.swiggyCloneBackend.service.ExampleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/examples")
public class ExampleController {

    private ExampleService exampleService;

    public ExampleController(ExampleService exampleService){
        this.exampleService = exampleService;
    }
    @PostMapping
    public ResponseEntity<Example> createExample(@RequestBody  Example example){

        Example exampleCreated=exampleService.createExample(example);

        return ResponseEntity.status(HttpStatus.CREATED).body(exampleCreated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Example> getExample(@PathVariable Long id){
        Example exampleResp= exampleService.getExample(id);
        if(exampleResp==null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(exampleResp);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<Example>> getAllExample(){
        List<Example> exampleList= exampleService.getAllExample();
        if(exampleList.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(exampleList);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Example> updateExample(@PathVariable Long id,@RequestBody Example exampleReq){
        Example exampleResp= exampleService.updateExample(id,exampleReq);
        if(exampleResp==null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(exampleResp);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExample(@PathVariable Long id){
         Boolean isDeleted=exampleService.deleteExample(id);
         if(!isDeleted){
             return ResponseEntity.notFound().build();
         }
         return ResponseEntity.ok("Record Deleted");
    }
}
